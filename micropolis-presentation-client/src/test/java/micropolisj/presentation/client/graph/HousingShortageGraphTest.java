package micropolisj.presentation.client.graph;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.statistics.History;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.Test;

class HousingShortageGraphTest {
  private final GraphBoard board = new GraphBoard(new History(), new RecordingEvents(), () -> true);

  @Test
  void tellsThatItsMomentsSpeakOfAShortage() {
    board.setHousingWording(HousingWording.shortageIf(() -> true));

    assertThat(board.view().housingShortage()).isTrue();
  }
}
