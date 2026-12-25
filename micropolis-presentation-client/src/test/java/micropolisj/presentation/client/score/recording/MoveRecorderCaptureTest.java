package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.move.CloseReason;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.presentation.client.history.TimeTravel;
import org.junit.jupiter.api.Test;

class MoveRecorderCaptureTest {
  private final PlayedTown played = new PlayedTown();

  @Test
  void notesTheKeyWordWhereItPays() {
    played.typeKeyword();

    assertThat(played.getTown().moves()).containsExactly(new KeywordMove());
  }

  @Test
  void closesTheLogWhenTheCityGoesBack() {
    played.run(1);
    TimeTravel travel = played.getHistory().travel();

    travel.travelTo(
        travel.getTimeline().current(), travel.getTimeline().current().moments().getFirst());

    assertThat(played.getTown().getRecorder().getLog().orElseThrow().getCloseReason())
        .contains(CloseReason.WENT_BACK);
  }
}
