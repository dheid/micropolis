package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.ZoneStatus;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ToolsTest {

  @ParameterizedTest
  @EnumSource(
      value = MicropolisTool.class,
      names = {
        "RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL", "FIRE", "POLICE", "STADIUM", "SEAPORT",
        "POWERPLANT", "NUCLEAR", "AIRPORT", "PARK", "WIRE", "ROADS", "RAIL"
      })
  void toolBuildsOnEmptyLandAndChargesMoney(MicropolisTool tool) {
    Micropolis city = TestTown.flatCity(1);
    int funds = city.getBudget().getTotalFunds();
    // seaports must touch water
    if (tool == MicropolisTool.SEAPORT) {
      for (int y = 0; y < city.getHeight(); y++) {
        city.setTile(36, y, RIVER);
        city.setTile(37, y, RIVER);
      }
    }

    ToolResult result = TestTown.build(city, tool, 30, 30);

    assertThat(result).isEqualTo(ToolResult.SUCCESS);
    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
    assertThat(city.getTile(30, 30)).isNotEqualTo(DIRT);
  }

  @Test
  void toolFailsWithInsufficientFunds() {
    Micropolis city = TestTown.flatCity(1);
    city.setFunds(10);

    ToolResult result = TestTown.build(city, MicropolisTool.AIRPORT, 30, 30);

    assertThat(result).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
    assertThat(city.getTile(30, 30)).isEqualTo(DIRT);
    assertThat(city.getBudget().getTotalFunds()).isEqualTo(10);
  }

  @Test
  void toolFailsOutsideOfMap() {
    Micropolis city = TestTown.flatCity(1);

    assertThat(TestTown.build(city, MicropolisTool.RESIDENTIAL, 0, 0)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void zoneCannotBeBuiltOverAnotherZone() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    int funds = city.getBudget().getTotalFunds();

    ToolResult result = TestTown.build(city, MicropolisTool.COMMERCIAL, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.SUCCESS);
    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void previewDoesNotChangeTheCity() {
    Micropolis city = TestTown.flatCity(1);
    int funds = city.getBudget().getTotalFunds();

    ToolPreview preview = MicropolisTool.RESIDENTIAL.beginStroke(city, 30, 30).getPreview();

    assertThat(preview).isNotNull();
    assertThat(city.getTile(30, 30)).isEqualTo(DIRT);
    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void bulldozerDestroysBuildingWithExplosions() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);

    TestTown.buildOk(city, MicropolisTool.BULLDOZER, 30, 30);

    // a bulldozed zone leaves small explosions that burn out to rubble/dirt
    assertThat(TestTown.countTiles(city, TileConstants.TINYEXP, TileConstants.TINYEXP + 7))
        .isEqualTo(9);
  }

  @Test
  void bulldozerOnEmptyLandDoesNothingUseful() {
    Micropolis city = TestTown.flatCity(1);

    ToolResult result = TestTown.build(city, MicropolisTool.BULLDOZER, 30, 30);

    assertThat(result).isNotEqualTo(ToolResult.INSUFFICIENT_FUNDS);
    assertThat(city.getTile(30, 30)).isEqualTo(DIRT);
  }

  @Test
  void draggingARoadBuildsALine() {
    Micropolis city = TestTown.flatCity(1);

    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, 20, 30);
    stroke.dragTo(40, 30);
    ToolResult result = stroke.apply();

    assertThat(result).isEqualTo(ToolResult.SUCCESS);
    for (int x = 20; x <= 40; x++) {
      assertThat(TileConstants.isRoadAny(city.getTile(x, 30))).as("x=%d", x).isTrue();
    }
  }

  @Test
  void roadsConnectAtCrossings() {
    Micropolis city = TestTown.flatCity(1);
    ToolStroke horizontal = MicropolisTool.ROADS.beginStroke(city, 20, 30);
    horizontal.dragTo(40, 30);
    horizontal.apply();
    ToolStroke vertical = MicropolisTool.ROADS.beginStroke(city, 30, 20);
    vertical.dragTo(30, 40);
    vertical.apply();

    assertThat(TileConstants.isRoadAny(city.getTile(30, 25))).isTrue();
    assertThat(TileConstants.isRoadAny(city.getTile(30, 35))).isTrue();
    assertThat(TileConstants.isRoadAny(city.getTile(30, 30))).isTrue();
  }

  @Test
  void railAndWireLinesCanBeDragged() {
    Micropolis city = TestTown.flatCity(1);

    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, 30);
    rail.dragTo(30, 30);
    rail.apply();
    ToolStroke wire = MicropolisTool.WIRE.beginStroke(city, 20, 35);
    wire.dragTo(30, 35);
    wire.apply();

    assertThat(TileConstants.isRailAny(city.getTile(25, 30))).isTrue();
    assertThat(city.getTile(25, 35)).isNotEqualTo(DIRT);
  }

  @Test
  void roadOverWaterBuildsBridge() {
    Micropolis city = TestTown.flatCity(1);
    for (int x = 20; x < 30; x++) {
      city.setTile(x, 30, RIVER);
    }
    int funds = city.getBudget().getTotalFunds();

    ToolStroke stroke = MicropolisTool.ROADS.beginStroke(city, 15, 30);
    stroke.dragTo(35, 30);
    ToolResult result = stroke.apply();

    assertThat(result).isEqualTo(ToolResult.SUCCESS);
    assertThat(TileConstants.isRoadAny(city.getTile(15, 30))).isTrue();
    assertThat(TileConstants.isRoadAny(city.getTile(35, 30))).isTrue();
    assertThat(city.getBudget().getTotalFunds()).isLessThan(funds);
  }

  @Test
  void queryZoneStatusDescribesABuilding() {
    Micropolis city = TestTown.town(1);

    ZoneStatus status = city.queryZoneStatus(25, 23);

    assertThat(status).isNotNull();
    assertThat(status.getLandValue()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void toolSizesAndCostsAreConsistent() {
    for (MicropolisTool tool : MicropolisTool.values()) {
      assertThat(tool.getSize()).isBetween(1, 6);
      assertThat(tool.getCost()).isGreaterThanOrEqualTo(0);
    }
  }
}
