package micropolisj.presentation.client.minimap;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.function.IntSupplier;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.district.Districts;
import org.jspecify.annotations.Nullable;

/**
 * The districts that the small map shows. They are computed when their map is chosen and when the
 * whole map is replaced, and after tiles changed when the simulation reports in a later month, so
 * at most once a month and never while the game is paused. While another map is shown, the city is
 * not followed at all.
 */
public final class ShownDistricts {
  private static final int WEEKS_PER_MONTH = 4;

  /** The sections of the map of the districts, empty while another map is shown. */
  @Getter private List<MiniMapShade> shades = List.of();

  /** Called when a change of the city changed the districts. */
  @Setter private Runnable listener = () -> {};

  private final MapListener changes =
      new DistrictChangeListener(this::tileChanged, this::reported, this::recompute);
  private IntSupplier cityTime = () -> 0;
  private @Nullable MapSource city;
  private boolean changed;
  private int month;

  /** Sets the time of the city in weeks, which tells the months apart. */
  public void setCityTime(IntSupplier newCityTime) {
    cityTime = checkNotNull(newCityTime);
    month = currentMonth();
  }

  /** Follows the city while the map state shows the districts, and lets it go otherwise. */
  public void show(MapSource shown, MapState state) {
    MapSource next = state == MapState.DISTRICT_OVERLAY ? checkNotNull(shown) : null;
    MapSource followed = city;
    if (followed == null ? next == null : followed.equals(next)) {
      return;
    }
    if (followed != null) {
      followed.events().unsubscribe(changes);
    }
    city = next;
    if (next == null) {
      shades = List.of();
    } else {
      next.events().subscribe(changes);
      compute(next);
    }
  }

  private void tileChanged() {
    changed = true;
  }

  private void reported() {
    if (changed && currentMonth() != month) {
      recompute();
    }
  }

  private void recompute() {
    List<MiniMapShade> before = shades;
    compute(checkNotNull(city));
    if (!shades.equals(before)) {
      listener.run();
    }
  }

  private void compute(MapSource followed) {
    shades = DistrictShades.shadesOf(Districts.divide(followed.tiles()));
    changed = false;
    month = currentMonth();
  }

  private int currentMonth() {
    return cityTime.getAsInt() / WEEKS_PER_MONTH;
  }
}
