package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The census and the query of the stage and the large park without any power (#1141). */
class CultureBuildingZoneTest {

  private static final int STAGE = 30;
  private static final int PARK = 40;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private void build(MicropolisTool tool, int at) {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, tool, at, at);
  }

  private int counted(CensusCounter counter) {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());
    return parts.getCensus().get(counter);
  }

  @Test
  void countsTheStage() {
    build(MicropolisTool.STAGE, STAGE);

    assertThat(counted(CensusCounter.OPEN_AIR_STAGE)).isEqualTo(1);
  }

  @Test
  void countsTheStageAsAZoneWithoutPower() {
    build(MicropolisTool.STAGE, STAGE);

    assertThat(counted(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }

  @Test
  void countsTheLargePark() {
    build(MicropolisTool.LARGE_PARK, PARK);

    assertThat(counted(CensusCounter.LARGE_PARK)).isEqualTo(1);
  }

  @Test
  void countsTheLargeParkNeitherAsDarkNorAsPowered() {
    build(MicropolisTool.LARGE_PARK, PARK);

    assertThat(
            new int[] {
              counted(CensusCounter.LARGE_PARK),
              counted(CensusCounter.UNPOWERED_ZONE),
              counted(CensusCounter.POWERED_ZONE)
            })
        .containsExactly(1, 0, 0);
  }

  @Test
  void neverShowsTheLargeParkAsUnpowered() {
    build(MicropolisTool.LARGE_PARK, PARK);

    assertThat(city.getCityMap().isTilePowered(PARK, PARK)).isTrue();
  }

  @Test
  void namesTheStageWithDescription35() {
    build(MicropolisTool.STAGE, STAGE);

    assertThat(city.getZoneQuery().statusAt(STAGE, STAGE).getBuilding()).isEqualTo(35);
  }

  @Test
  void namesTheLargeParkWithDescription36() {
    build(MicropolisTool.LARGE_PARK, PARK);

    assertThat(city.getZoneQuery().statusAt(PARK, PARK).getBuilding()).isEqualTo(36);
  }

  @Test
  void repairsATileOfBoth() {
    build(MicropolisTool.STAGE, STAGE);
    build(MicropolisTool.LARGE_PARK, PARK);
    city.getCityMap().setTile(STAGE - 1, STAGE - 1, (char) 0);
    city.getCityMap().setTile(PARK - 1, PARK - 1, (char) 0);
    TownFixture.tick(city, 200);

    assertThat(
            new int[] {
              city.getCityMap().getTile(STAGE - 1, STAGE - 1),
              city.getCityMap().getTile(PARK - 1, PARK - 1)
            })
        .containsExactly(1080, 1090);
  }
}
