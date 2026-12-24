package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.WIDE_HEAVY_TRAFFIC;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.ZoneFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The mini maps of one kind of zone keep the wide roads, as they keep the normal ones. */
class MiniMapWideRoadTest {

  private static MiniMapCell cell(char road, MapState state) {
    return MiniMapScene.cellAt(FixedMap.uniform(road), state, ZoneFilter.open(), 1, 1);
  }

  @ParameterizedTest
  @EnumSource(names = {"RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL"})
  void mapsOfOneKindOfZoneKeepTheWideRoads(MapState state) {
    assertThat(cell(WIDE_ROADS, state)).isEqualTo(MiniMapCell.ofTile(WIDE_ROADS));
  }

  @Test
  void theyKeepTheWideRoadsWithCarsToo() {
    assertThat(cell(WIDE_HEAVY_TRAFFIC, MapState.RESIDENTIAL))
        .isEqualTo(MiniMapCell.ofTile(WIDE_HEAVY_TRAFFIC));
  }
}
