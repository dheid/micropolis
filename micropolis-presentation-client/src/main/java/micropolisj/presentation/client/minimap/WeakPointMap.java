package micropolisj.presentation.client.minimap;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.network.NetworkWeakPoints;
import micropolisj.presentation.client.network.WeakSection;

/**
 * A map of the small map that marks the weak points of a network.
 *
 * @param state the map
 * @param legendKey the text key of the legend that explains the mark
 * @param marks the places to mark on a map of tiles
 */
public record WeakPointMap(
    MapState state, String legendKey, Function<TileView, List<CityLocation>> marks) {

  /** How many weak points a map marks at most, the ones that cut off the most zones. */
  static final int MARKED_WEAK_POINTS = 20;

  private static final WeakPointMap POWER =
      new WeakPointMap(MapState.POWER_OVERLAY, "legend.weak_power", WeakPointMap::powerLines);

  /** The marking of the map {@code state}, empty for a map without weak points in {@code mode}. */
  public static Optional<WeakPointMap> forMap(MapState state, GameMode mode) {
    return mode == GameMode.MODERN && state == POWER.state ? Optional.of(POWER) : Optional.empty();
  }

  private static List<CityLocation> powerLines(TileView map) {
    return marksOf(NetworkWeakPoints.ofPower().find(map));
  }

  /**
   * The places to mark of the sections: the middles of the {@link #MARKED_WEAK_POINTS} sections
   * that cut off the most zones, in the search order for equal numbers. A large city has about a
   * hundred weak points, and a player sees where a second line pays off only if the largest ones
   * are marked.
   */
  static List<CityLocation> marksOf(List<WeakSection> sections) {
    return sections.stream()
        .sorted(Comparator.comparingInt(WeakSection::zonesCutOff).reversed())
        .limit(MARKED_WEAK_POINTS)
        .map(WeakSection::middle)
        .toList();
  }
}
