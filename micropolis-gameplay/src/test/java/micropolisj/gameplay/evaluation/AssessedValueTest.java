package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import org.junit.jupiter.api.Test;

class AssessedValueTest {

  @Test
  void valuesAWindPlantAtItsPrice() {
    Census census = new Census();
    census.add(CensusCounter.WIND_PLANT, 2);

    assertThat(AssessedValue.assess(census)).isEqualTo(1_000_000);
  }

  @Test
  void valuesASolarPlantAtItsPrice() {
    Census census = new Census();
    census.add(CensusCounter.SOLAR_PLANT, 2);

    assertThat(AssessedValue.assess(census)).isEqualTo(8_000_000);
  }

  @Test
  void valuesACityHallAtItsPrice() {
    Census census = new Census();
    census.add(CensusCounter.CITY_HALL, 2);

    assertThat(AssessedValue.assess(census)).isEqualTo(10_000_000);
  }

  @Test
  void valuesATrainStationAtItsPrice() {
    Census census = new Census();
    census.add(CensusCounter.TRAIN_STATION, 2);

    assertThat(AssessedValue.assess(census)).isEqualTo(3_000_000);
  }

  @Test
  void valuesAMuseumAtItsPrice() {
    Census census = new Census();
    census.add(CensusCounter.MUSEUM, 2);

    assertThat(AssessedValue.assess(census)).isEqualTo(4_000_000);
  }
}
