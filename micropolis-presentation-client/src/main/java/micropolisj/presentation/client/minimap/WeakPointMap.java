package micropolisj.presentation.client.minimap;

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

  private static final WeakPointMap POWER =
      new WeakPointMap(MapState.POWER_OVERLAY, "legend.weak_power", WeakPointMap::powerLines);

  /** The marking of the map {@code state}, empty for a map without weak points in {@code mode}. */
  public static Optional<WeakPointMap> forMap(MapState state, GameMode mode) {
    return mode == GameMode.MODERN && state == POWER.state ? Optional.of(POWER) : Optional.empty();
  }

  private static List<CityLocation> powerLines(TileView map) {
    return NetworkWeakPoints.ofPower().find(map).stream().map(WeakSection::middle).toList();
  }
}
