package micropolisj.presentation.client.minimap;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import micropolisj.foundation.map.MapState;

/**
 * The legend of a map of values: the words for its two ends, as text keys, and the colors of its
 * levels between them, as ARGB, in the order of the words.
 */
public record MiniMapLegend(String startKey, String endKey, List<Integer> colors) {
  private static final Map<MapState, MiniMapLegend> LEGENDS = legends();

  /** Copies the colors, so that the legend cannot change. */
  public MiniMapLegend {
    colors = List.copyOf(colors);
  }

  /** The legend of the map {@code state}, empty for the maps without levels. */
  public static Optional<MiniMapLegend> forMap(MapState state) {
    return Optional.ofNullable(LEGENDS.get(state));
  }

  private static Map<MapState, MiniMapLegend> legends() {
    MiniMapLegend lowToHigh = levels("legend.low", "legend.high");
    MiniMapLegend coverage = levels("legend.weak", "legend.strong");
    Map<MapState, MiniMapLegend> legends = new EnumMap<>(MapState.class);
    legends.put(MapState.POPDEN_OVERLAY, levels("legend.sparse", "legend.dense"));
    legends.put(MapState.LANDVALUE_OVERLAY, lowToHigh);
    legends.put(MapState.CRIME_OVERLAY, lowToHigh);
    legends.put(MapState.POLLUTE_OVERLAY, lowToHigh);
    legends.put(MapState.TRAFFIC_OVERLAY, levels("legend.light", "legend.heavy"));
    legends.put(MapState.FIRE_OVERLAY, coverage);
    legends.put(MapState.POLICE_OVERLAY, coverage);
    legends.put(
        MapState.GROWTHRATE_OVERLAY,
        new MiniMapLegend("legend.falling", "legend.rising", MiniMapLevels.GROWTHS));
    return Map.copyOf(legends);
  }

  private static MiniMapLegend levels(String startKey, String endKey) {
    return new MiniMapLegend(startKey, endKey, MiniMapLevels.LEVELS);
  }
}
