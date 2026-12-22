package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.NUMBER_MASK;
import static micropolisj.foundation.map.TileConstants.isConductive;
import static micropolisj.foundation.map.TileConstants.isConstructed;
import static micropolisj.foundation.map.TileConstants.isRailAny;
import static micropolisj.foundation.map.TileConstants.isRoadAny;
import static micropolisj.foundation.map.TileConstants.isZoneAny;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import micropolisj.foundation.map.MapState;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.foundation.view.ZoneFilter;

/**
 * What the small map shows of a city in a map state: for each tile an image or a color, and the
 * overlay sections shaded over them. A front end only draws it.
 */
public final class MiniMapScene {
  /** The edge of a tile on the small map, in pixels at 100 %. */
  public static final int TILE_SIZE = 3;

  private static final int UNPOWERED = 0xff1c1c9c; // dark blue
  private static final int POWERED = 0xfffff27a; // light yellow
  private static final int CONDUCTIVE = 0xffbfbfbf; // light gray
  private static final int LAST_UNDEVELOPED_TILE = 63;
  // makes weak pollution visible
  private static final int POLLUTION_OFFSET = 10;

  // the map states that show every tile as it is are missing
  private static final Map<MapState, TileRule> RULES =
      new EnumMap<>(
          Map.of(
              MapState.RESIDENTIAL,
              zonesOnly(TileConstants::isResidentialZoneAny),
              MapState.COMMERCIAL,
              zonesOnly(TileConstants::isCommercialZone),
              MapState.INDUSTRIAL,
              zonesOnly(TileConstants::isIndustrialZone),
              MapState.TRANSPORT,
              (city, x, y, tile) -> MiniMapCell.ofTile(withoutBuildings(tile)),
              MapState.TRAFFIC_OVERLAY,
              (city, x, y, tile) ->
                  shaded(city.overlays().trafficDensity().valueAt(x, y), withoutBuildings(tile)),
              MapState.POWER_OVERLAY,
              MiniMapScene::powerCell,
              MapState.LANDVALUE_OVERLAY,
              (city, x, y, tile) -> shaded(city.overlays().landValue().valueAt(x, y), tile)));

  // the maps without an overlay drawn over whole sections are missing
  private static final Map<MapState, Function<CityOverlays, OverlayView>> OVERLAYS =
      new EnumMap<>(
          Map.of(
              MapState.POLICE_OVERLAY, CityOverlays::policeCoverage,
              MapState.FIRE_OVERLAY, CityOverlays::fireCoverage,
              MapState.CRIME_OVERLAY, CityOverlays::crime,
              MapState.POLLUTE_OVERLAY, CityOverlays::pollution,
              MapState.GROWTHRATE_OVERLAY, CityOverlays::growthRate,
              MapState.POPDEN_OVERLAY, CityOverlays::populationDensity));

  private MiniMapScene() {}

  /** What the tile at the place shows in the map state. */
  public static MiniMapCell cellAt(
      MapSource city, MapState state, ZoneFilter filter, int x, int y) {
    char tile = city.tiles().getTile(x, y);
    if (state == MapState.FILTER_OVERLAY) {
      return filteredCell(city, filter, x, y, tile);
    }
    TileRule rule = RULES.get(state);
    return rule == null ? MiniMapCell.ofTile(tile) : rule.cell(city, x, y, tile);
  }

  /** The sections of the overlay of the state, if it is one drawn over whole sections. */
  public static List<MiniMapShade> shades(MapSource city, MapState state) {
    Function<CityOverlays, OverlayView> overlay = OVERLAYS.get(state);
    if (overlay == null) {
      return List.of();
    }
    OverlayView map = overlay.apply(city.overlays());
    IntUnaryOperator colors = colors(state);
    List<MiniMapShade> shades = new ArrayList<>();
    for (int y = 0; y < map.getRows(); y++) {
      for (int x = 0; x < map.getColumns(); x++) {
        int color = colors.applyAsInt(map.cellAt(x, y));
        if (color != MiniMapLevels.NONE) {
          int size = map.getCellSize();
          shades.add(new MiniMapShade(x * size, y * size, size, color));
        }
      }
    }
    return List.copyOf(shades);
  }

  private static IntUnaryOperator colors(MapState state) {
    if (state == MapState.GROWTHRATE_OVERLAY) {
      return MiniMapLevels::growth;
    }
    int offset = state == MapState.POLLUTE_OVERLAY ? POLLUTION_OFFSET : 0;
    return value -> MiniMapLevels.level(offset + value);
  }

  // as in the original, each built tile is judged by the values at its own place
  private static MiniMapCell filteredCell(
      MapSource city, ZoneFilter filter, int x, int y, char tile) {
    boolean built = (tile & NUMBER_MASK) > LAST_UNDEVELOPED_TILE;
    return MiniMapCell.ofTile(built && !filter.accepts(city.overlays(), x, y) ? DIRT : tile);
  }

  private static TileRule zonesOnly(IntPredicate shown) {
    return (city, x, y, tile) ->
        MiniMapCell.ofTile(isZoneAny(tile) && !shown.test(tile) ? DIRT : tile);
  }

  private static int withoutBuildings(int tile) {
    return isConstructed(tile) && !isRoadAny(tile) && !isRailAny(tile) ? DIRT : tile;
  }

  private static MiniMapCell powerCell(MapSource city, int x, int y, char tile) {
    if ((tile & NUMBER_MASK) <= LAST_UNDEVELOPED_TILE) {
      return MiniMapCell.ofTile(tile & NUMBER_MASK);
    }
    if (isZoneCenter(tile)) {
      return MiniMapCell.ofColor(city.tiles().isTilePowered(x, y) ? POWERED : UNPOWERED);
    }
    return isConductive(tile) ? MiniMapCell.ofColor(CONDUCTIVE) : MiniMapCell.ofTile(DIRT);
  }

  // a value high enough to be shown replaces the tile by its color
  private static MiniMapCell shaded(int value, int tile) {
    int color = MiniMapLevels.level(value);
    return color == MiniMapLevels.NONE ? MiniMapCell.ofTile(tile) : MiniMapCell.ofColor(color);
  }
}
