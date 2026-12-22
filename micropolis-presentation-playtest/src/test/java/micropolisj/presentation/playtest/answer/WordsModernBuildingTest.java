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
  void namesTheTrainStation() {
    assertThat(Words.building(38)).isEqualTo("TRAIN_STATION");
  }
}
