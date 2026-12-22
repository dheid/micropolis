package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** How many zones lose their power with a large building. */
class DemolitionCheckTest {
  private final DemolitionTown town = new DemolitionTown();

  @Test
  void countsTheZonesThatOnlyThePlantFeeds() {
    town.buildPlantWithFourZones();

    assertThat(town.zonesLosingPowerWithThePlant()).isEqualTo(4);
  }

  @Test
  void countsNothingWhileAnotherPlantSuppliesAll() {
    town.buildPlantWithFourZones();
    town.build(MicropolisTool.POWERPLANT, 30, 10);

    assertThat(town.zonesLosingPowerWithThePlant()).isZero();
  }

  @Test
  void countsTheZonesThatTheRemainingPlantCannotSupply() {
    town.buildTwoPlantsWithManyZones();

    assertThat(town.zonesLosingPowerWithThePlant()).isPositive();
  }

  @Test
  void countsTheZonesBehindAStadium() {
    town.build(MicropolisTool.POWERPLANT, 10, 10);
    town.build(MicropolisTool.STADIUM, 14, 10);
    town.build(MicropolisTool.RESIDENTIAL, 18, 10);
    town.build(MicropolisTool.RESIDENTIAL, 21, 10);
    town.build(MicropolisTool.RESIDENTIAL, 24, 10);

    assertThat(town.getCheck().zonesLosingPower(town.bulldozer(14, 10))).isEqualTo(3);
  }

  @Test
  void leavesOutZonesThatWereDarkBefore() {
    town.buildPlantWithFourZones();
    town.build(MicropolisTool.RESIDENTIAL, 60, 60);

    assertThat(town.zonesLosingPowerWithThePlant()).isEqualTo(4);
  }

  @Test
  void leavesOutADarkZoneThatStillHasThePowerBit() {
    town.buildPlantWithFourZones();
    town.build(MicropolisTool.RESIDENTIAL, 60, 60);
    town.getCity().getCityMap().setTilePower(60, 60, /* power= */ true);

    assertThat(town.zonesLosingPowerWithThePlant()).isEqualTo(4);
  }

  @Test
  void countsNothingInTheClassicMode() {
    town.buildPlantWithFourZones();
    town.getCity().getSettings().setMode(GameMode.CLASSIC);

    assertThat(town.zonesLosingPowerWithThePlant()).isZero();
  }
}
