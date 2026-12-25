package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.RACE;
import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static micropolisj.presentation.client.score.sharing.Sharing.TODAY;
import static micropolisj.presentation.client.score.sharing.Sharing.entry;
import static micropolisj.presentation.client.score.sharing.Sharing.publication;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What stays although the player has another result on the board. */
class OnePerBoardKeepTest {

  private static Submission sent(int number, int value, SubmissionState state, ScoreBoard board) {
    return publication(entry(board, number, value), number, state, TODAY);
  }

  private static Submission sent(int number, int value, SubmissionState state) {
    return sent(number, value, state, TEN_YEARS);
  }

  private static Submission listed(int number, int value) {
    return sent(number, value, SubmissionState.LISTED);
  }

  @Test
  void keepsABetterOneThatIsStillBeingChecked() {
    assertThat(OnePerBoard.owed(List.of(listed(1, 100), sent(2, 200, SubmissionState.TAKEN))))
        .isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"UNCONFIRMED", "REFUSED"})
  void leavesWhatIsNotOnTheServer(SubmissionState state) {
    assertThat(OnePerBoard.owed(List.of(sent(1, 100, state), listed(2, 200)))).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"TAKEN", "REFUSED"})
  void removesNothingBeforeTheBetterOneIsInTheList(SubmissionState state) {
    assertThat(OnePerBoard.owed(List.of(listed(1, 100), sent(2, 200, state)))).isEmpty();
  }

  @Test
  void looksAtEveryBoardByItself() {
    assertThat(OnePerBoard.owed(List.of(listed(1, 100), sent(2, 90, SubmissionState.LISTED, RACE))))
        .isEmpty();
  }
}
