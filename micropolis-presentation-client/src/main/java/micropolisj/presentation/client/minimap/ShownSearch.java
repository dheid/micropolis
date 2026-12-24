package micropolisj.presentation.client.minimap;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.function.Function;
import java.util.function.IntSupplier;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.MapSource;
import org.jspecify.annotations.Nullable;

/**
 * What a search of the whole map found, for the small map to show, such as the districts. It
 * searches when the map that shows it is chosen and when the whole map is replaced, and after tiles
 * changed when the simulation reports in a later month, so at most once a month and never while the
 * game is paused. While nothing is searched, the city is not followed at all.
 */
public final class ShownSearch<T> {
  private static final int WEEKS_PER_MONTH = 4;

  /** What the last search found, empty while nothing is searched. */
  @Getter private List<T> found = List.of();

  /** Called when a change of the city changed what is found. */
  @Setter private Runnable listener = () -> {};

  private final MapListener changes =
      new MapChangeListener(this::tileChanged, this::reported, this::searchAgain);
  private IntSupplier cityTime = () -> 0;
  private @Nullable MapSource city;
  private @Nullable Function<TileView, List<T>> search;
  private boolean changed;
  private int month;

  /** Sets the time of the city in weeks, which tells the months apart. */
  public void setCityTime(IntSupplier newCityTime) {
    cityTime = checkNotNull(newCityTime);
    month = currentMonth();
  }

  /** Follows the city to search it with {@code wanted}, or lets it go if that is null. */
  void show(MapSource shown, @Nullable Function<TileView, List<T>> wanted) {
    MapSource next = wanted == null ? null : checkNotNull(shown);
    MapSource followed = city;
    boolean sameCity = followed == null ? next == null : followed.equals(next);
    if (sameCity && (wanted == null ? search == null : wanted.equals(search))) {
      return;
    }
    if (followed != null) {
      followed.events().unsubscribe(changes);
    }
    city = next;
    search = wanted;
    if (next == null) {
      found = List.of();
    } else {
      next.events().subscribe(changes);
      searchIn(next);
    }
  }

  /** Searches again, if anything is searched, after something other than the tiles changed. */
  void refresh() {
    if (city != null) {
      searchAgain();
    }
  }

  private void tileChanged() {
    changed = true;
  }

  private void reported() {
    if (changed && currentMonth() != month) {
      searchAgain();
    }
  }

  private void searchAgain() {
    List<T> before = found;
    searchIn(checkNotNull(city));
    if (!found.equals(before)) {
      listener.run();
    }
  }

  private void searchIn(MapSource followed) {
    found = List.copyOf(checkNotNull(search).apply(followed.tiles()));
    changed = false;
    month = currentMonth();
  }

  private int currentMonth() {
    return cityTime.getAsInt() / WEEKS_PER_MONTH;
  }
}
