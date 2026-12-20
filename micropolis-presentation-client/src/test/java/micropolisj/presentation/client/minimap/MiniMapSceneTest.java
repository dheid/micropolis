package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.MapState;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.ZoneFilter;
import org.junit.jupiter.api.Test;

class MiniMapSceneTest {
  private static final int LIGHT_GRAY = 0xffbfbfbf;
  private static final int ORANGE = 0xffff9e1f;

  private static MiniMapCell cell(MapSource city, MapState state) {
    return MiniMapScene.cellAt(city, state, ZoneFilter.open(), 1, 1);
  }

  @Test
  void allShowsEveryTileAsItIs() {
    assertThat(cell(FixedMap.uniform(HOSPITAL), MapState.ALL))
        .isEqualTo(MiniMapCell.ofTile(HOSPITAL));
  }

  @Test
  void zonesOfAnotherKindAreDirt() {
    assertThat(cell(FixedMap.uniform(COMBASE), MapState.RESIDENTIAL))
        .isEqualTo(MiniMapCell.ofTile(DIRT));
  }

  @Test
  void transportKeepsTheRoads() {
    assertThat(cell(FixedMap.uniform(ROADBASE), MapState.TRANSPORT))
        .isEqualTo(MiniMapCell.ofTile(ROADBASE));
  }

  @Test
  void transportHidesTheBuildings() {
    assertThat(cell(FixedMap.uniform(HOSPITAL), MapState.TRANSPORT))
        .isEqualTo(MiniMapCell.ofTile(DIRT));
  }

  @Test
  void poweredZoneCentersAreYellow() {
    assertThat(cell(FixedMap.poweredOrNot(HOSPITAL, /* powered= */ true), MapState.POWER_OVERLAY))
        .isEqualTo(MiniMapCell.ofColor(0xfffff27a));
  }

  @Test
  void unpoweredZoneCentersAreDarkBlue() {
    assertThat(cell(FixedMap.poweredOrNot(HOSPITAL, /* powered= */ false), MapState.POWER_OVERLAY))
        .isEqualTo(MiniMapCell.ofColor(0xff1c1c9c));
  }

  @Test
  void conductorsOfThePowerGridAreGray() {
    assertThat(cell(FixedMap.uniform(POWERBASE), MapState.POWER_OVERLAY))
        .isEqualTo(MiniMapCell.ofColor(LIGHT_GRAY));
  }

  @Test
  void highTrafficReplacesTheTileByItsColor() {
    assertThat(cell(FixedMap.shadedBy(120), MapState.TRAFFIC_OVERLAY))
        .isEqualTo(MiniMapCell.ofColor(ORANGE));
  }

  @Test
  void lowLandValueShowsTheTile() {
    assertThat(cell(FixedMap.shadedBy(49), MapState.LANDVALUE_OVERLAY))
        .isEqualTo(MiniMapCell.ofTile(DIRT));
  }
}
