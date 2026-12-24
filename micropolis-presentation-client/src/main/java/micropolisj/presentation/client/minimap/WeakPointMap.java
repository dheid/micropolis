package micropolisj.presentation.client.minimap;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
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

  private static final Map<MapState, String> LEGEND_KEYS =
      Map.of(
          MapState.POWER_OVERLAY, "legend.weak_power",
          MapState.TRAFFIC_OVERLAY, "legend.weak_road");

  /**
   * The marking of the map {@code state}, empty for a map without weak points in {@code mode}. The
   * roads of the traffic map count rails as roads while {@code railsCountAsRoads} is on, read at
   * each search, so that a changed rule reaches the next one.
   */
  public static Optional<WeakPointMap> forMap(
      MapState state, GameMode mode, BooleanSupplier railsCountAsRoads) {
    return legendKey(state, mode)
        .map(key -> new WeakPointMap(state, key, marking(state, railsCountAsRoads)));
  }

  /**
   * The text key of the legend of the map {@code state}, empty without weak points in {@code mode}.
   */
  public static Optional<String> legendKey(MapState state, GameMode mode) {
    return mode == GameMode.MODERN ? Optional.ofNullable(LEGEND_KEYS.get(state)) : Optional.empty();
  }

  private static Function<TileView, List<CityLocation>> marking(
      MapState state, BooleanSupplier railsCountAsRoads) {
    return state == MapState.POWER_OVERLAY
        ? WeakPointMap::powerLines
        : map -> roadLines(map, railsCountAsRoads.getAsBoolean());
  }

  private static List<CityLocation> powerLines(TileView map) {
    return marksOf(NetworkWeakPoints.ofPower().find(map));
  }

  private static List<CityLocation> roadLines(TileView map, boolean railsCountAsRoads) {
    return marksOf(NetworkWeakPoints.ofRoads(railsCountAsRoads).find(map));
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
