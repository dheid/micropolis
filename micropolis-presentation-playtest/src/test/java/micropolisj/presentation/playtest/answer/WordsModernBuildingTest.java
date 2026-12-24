package micropolisj.presentation.playtest.answer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The buildings of the modern mode are named by their description number. */
class WordsModernBuildingTest {

  @Test
  void namesTheMuseum() {
    assertThat(Words.building(34)).isEqualTo("MUSEUM");
  }

  @Test
  void namesTheOpenAirStage() {
    assertThat(Words.building(35)).isEqualTo("OPEN_AIR_STAGE");
  }

  @Test
  void namesTheLargePark() {
    assertThat(Words.building(36)).isEqualTo("LARGE_PARK");
  }

  @Test
  void namesTheCityHall() {
    assertThat(Words.building(37)).isEqualTo("CITY_HALL");
  }

  @Test
  void namesTheTrainStation() {
    assertThat(Words.building(38)).isEqualTo("TRAIN_STATION");
  }

  @Test
  void namesTheWideRoad() {
    assertThat(Words.building(39)).isEqualTo("WIDE_ROAD");
  }

  @Test
  void namesTheLastLandmark() {
    assertThat(Words.building(44)).isEqualTo("GOLDEN_OBELISK");
  }
}
