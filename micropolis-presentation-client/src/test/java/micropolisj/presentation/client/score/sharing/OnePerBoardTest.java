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

class OnePerBoardTest {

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
  void removesTheWorseOfTwoListed() {
    Submission worse = listed(1, 100);

    assertThat(OnePerBoard.owed(List.of(worse, listed(2, 200)))).containsExactly(worse);
  }

  @Test
  void removesANewOneThatIsWorseThanTheListedOne() {
    Submission worse = listed(2, 100);

    assertThat(OnePerBoard.owed(List.of(listed(1, 200), worse))).containsExactly(worse);
  }

  @ParameterizedTest
  @EnumSource(names = {"TAKEN", "UNANSWERED"})
  void removesAWorseOneThatMayStillEnterTheList(SubmissionState state) {
    Submission worse = sent(1, 100, state);

    assertThat(OnePerBoard.owed(List.of(worse, listed(2, 200)))).containsExactly(worse);
  }

  @Test
  void asksNotAgainForOneThatIsBeingRemoved() {
    Submission worse = sent(1, 100, SubmissionState.REMOVING);

    assertThat(OnePerBoard.owed(List.of(worse, listed(2, 200)))).isEmpty();
  }

  @Test
  void countsNoneThatIsBeingRemovedAsTheListedOne() {
    Submission better = sent(1, 200, SubmissionState.REMOVING);

    assertThat(OnePerBoard.owed(List.of(better, listed(2, 100)))).isEmpty();
  }

  @Test
  void keepsOneOfTwoEqualOnes() {
    Submission second = listed(2, 100);

    assertThat(OnePerBoard.owed(List.of(listed(1, 100), second))).containsExactly(second);
  }

  @Test
  void takesTheShorterTimeOfARaceForTheBetterOne() {
    Submission slower = sent(1, 200, SubmissionState.LISTED, RACE);

    assertThat(OnePerBoard.owed(List.of(slower, sent(2, 100, SubmissionState.LISTED, RACE))))
        .containsExactly(slower);
  }
}
