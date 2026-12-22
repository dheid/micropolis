package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The check looks at a copy, so that the played city stays as it is. */
class DemolitionCheckPlayedCityTest {
  private final DemolitionTown town = new DemolitionTown();

  DemolitionCheckPlayedCityTest() {
    town.buildPlantWithFourZones();
  }

  @Test
  void keepsThePlayedCity() {
    byte[] before = town.getCity().getStorage().toBytes();

    town.zonesLosingPowerWithThePlant();

    assertThat(town.getCity().getStorage().toBytes()).isEqualTo(before);
  }

  @Test
  void drawsNoNumberFromTheGeneratorOfThePlayedCity() {
    DemolitionTown twin = new DemolitionTown();
    twin.buildPlantWithFourZones();

    town.zonesLosingPowerWithThePlant();

    assertThat(town.getCity().getRandom().nextLong())
        .isEqualTo(twin.getCity().getRandom().nextLong());
  }
}
