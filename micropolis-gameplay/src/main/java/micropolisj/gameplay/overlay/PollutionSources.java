package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.getDescriptionNumber;
import static micropolisj.foundation.map.TileConstants.getPollutionValue;
import static micropolisj.foundation.map.TileConstants.isIndustrialZone;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.view.ZoneCause;

/**
 * Finds what pollutes a place most, which the pollution scan does not keep: it adds up the
 * emissions of the tiles around the place by kind of source.
 */
@RequiredArgsConstructor
public final class PollutionSources {
  /** How far from a place a source still counts, about as far as the scan spreads emissions. */
  private static final int RADIUS = 6;

  // the numbers of the tile descriptions in the tile definitions
  private static final int RADIOACTIVE_WASTE = 5;
  private static final int FIRE = 6;
  private static final int ROAD = 7;
  private static final int SEAPORT = 13;
  private static final int AIRPORT = 14;
  private static final int COAL_PLANT = 15;
  private static final int WIDE_ROAD = 39;

  private final CityMap map;
  private final RailNoise railNoise;
  private final WideRoadFumes wideRoadFumes;

  /** The kind of source that adds most pollution around {@code x}, {@code y}, if there is one. */
  public Optional<ZoneCause> mainSourceNear(int x, int y) {
    Map<ZoneCause, Integer> emitted = new EnumMap<>(ZoneCause.class);
    for (int row = y - RADIUS; row <= y + RADIUS; row++) {
      for (int column = x - RADIUS; column <= x + RADIUS; column++) {
        if (map.testBounds(column, row)) {
          addEmission(emitted, map.getTile(column, row), column, row);
        }
      }
    }
    return emitted.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey);
  }

  private void addEmission(Map<ZoneCause, Integer> emitted, int tile, int x, int y) {
    int pollution = getPollutionValue(tile) + wideRoadFumes.pollutionOf(tile, x, y);
    if (pollution > 0) {
      emitted.merge(sourceOf(tile), pollution, Integer::sum);
    }
    int noise = railNoise.pollutionOf(tile, x, y);
    if (noise > 0) {
      emitted.merge(ZoneCause.BUSY_RAILS_NEARBY, noise, Integer::sum);
    }
  }

  private static ZoneCause sourceOf(int tile) {
    if (isIndustrialZone(tile)) {
      return ZoneCause.INDUSTRY_NEARBY;
    }
    return switch (getDescriptionNumber(tile)) {
      case COAL_PLANT -> ZoneCause.COAL_PLANT_NEARBY;
      case ROAD, WIDE_ROAD -> ZoneCause.BUSY_ROADS_NEARBY;
      case RADIOACTIVE_WASTE, FIRE -> ZoneCause.WASTE_OR_FIRE_NEARBY;
      case SEAPORT, AIRPORT -> ZoneCause.INDUSTRY_NEARBY;
      default -> ZoneCause.POLLUTION_DRIFTS_IN;
    };
  }
}
