package micropolisj.presentation.client.minimap;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntSupplier;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.view.CityEventSource;
import org.jspecify.annotations.Nullable;

/**
 * The land value, crime and pollution of the city as they were when the year turned, so that a map
 * can show what rose and what fell. Nothing of it is saved: it is unknown until the first year
 * turns, and again after the whole map was replaced, as after loading or a jump in time.
 */
public final class YearStartOverlays {
  private static final int WEEKS_PER_YEAR = 48;

  private static final Map<MapState, Function<CityOverlays, OverlayView>> REMEMBERED =
      new EnumMap<>(
          Map.of(
              MapState.LANDVALUE_OVERLAY, CityOverlays::landValue,
              MapState.CRIME_OVERLAY, CityOverlays::crime,
              MapState.POLLUTE_OVERLAY, CityOverlays::pollution));

  private final Map<MapState, int[]> copies = new EnumMap<>(MapState.class);
  private final CityListener yearTurn = new YearTurnListener(this::evaluated);
  private final WholeMapListener replacement = new WholeMapListener(this::forget);
  private @Nullable MapSource city;
  private @Nullable CityEventSource events;
  private IntSupplier cityTime = () -> 0;
  private int year;

  /** Called when the copy of the start of the year is taken or forgotten. */
  @Setter private Runnable listener = () -> {};

  /** Whether the start of this year is remembered, so that {@link #change} can be asked. */
  @Getter private boolean known;

  /**
   * Remembers for another city from now on; the one before is let go.
   *
   * @param newCityTime the time of the city in weeks
   */
  public void follow(MapSource newCity, CityEventSource newEvents, IntSupplier newCityTime) {
    checkNotNull(newCity);
    checkNotNull(newEvents);
    checkNotNull(newCityTime);
    if (city != null) {
      city.events().unsubscribe(replacement);
    }
    if (events != null) {
      events.unsubscribe(yearTurn);
    }
    city = newCity;
    events = newEvents;
    cityTime = newCityTime;
    REMEMBERED.keySet().forEach(state -> copies.put(state, room(overlay(newCity, state))));
    forget();
    newCity.events().subscribe(replacement);
    newEvents.subscribe(yearTurn);
  }

  /**
   * How much the value at the tile rose since the year turned; negative if it fell.
   *
   * @param state the land value, crime or pollution overlay
   * @throws IllegalStateException if the start of the year is not {@link #isKnown known}
   */
  public int change(MapState state, int x, int y) {
    checkArgument(REMEMBERED.containsKey(state), "%s is not remembered", state);
    checkState(known, "the start of the year is not known");
    OverlayView overlay = overlay(checkNotNull(city), state);
    int size = overlay.getCellSize();
    int cell = y / size * overlay.getColumns() + x / size;
    return overlay.valueAt(x, y) - checkNotNull(copies.get(state))[cell];
  }

  private static OverlayView overlay(MapSource source, MapState state) {
    return checkNotNull(REMEMBERED.get(state)).apply(source.overlays());
  }

  private static int[] room(OverlayView overlay) {
    return new int[overlay.getColumns() * overlay.getRows()];
  }

  private void forget() {
    year = currentYear();
    if (known) {
      known = false;
      listener.run();
    }
  }

  // loading and jumping in time evaluate too, but in the year that is remembered then
  private void evaluated() {
    if (currentYear() != year) {
      year = currentYear();
      copy();
    }
  }

  private void copy() {
    MapSource followed = checkNotNull(city);
    copies.forEach((state, values) -> copy(values, overlay(followed, state)));
    known = true;
    listener.run();
  }

  private static void copy(int[] values, OverlayView overlay) {
    int columns = overlay.getColumns();
    for (int cell = 0; cell < values.length; cell++) {
      values[cell] = overlay.cellAt(cell % columns, cell / columns);
    }
  }

  private int currentYear() {
    return cityTime.getAsInt() / WEEKS_PER_YEAR;
  }
}
