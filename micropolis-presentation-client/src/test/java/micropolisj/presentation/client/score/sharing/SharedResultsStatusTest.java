package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static micropolisj.presentation.client.score.sharing.Sharing.TODAY;
import static micropolisj.presentation.client.score.sharing.Sharing.idOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.nio.file.Path;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Asking what became of published results. */
class SharedResultsStatusTest {

  private static final RunCheck LISTED = new RunCheck(CheckState.LISTED, null);

  @TempDir private Path folder;

  private Sharing sharing;

  @BeforeEach
  void start() {
    sharing = new Sharing(folder);
  }

  @Test
  void remembersThatAResultIsInTheList() {
    sharing.published(1, 100, SubmissionState.TAKEN);
    sharing.getServer().answerStatus(idOf(1), LISTED);

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.LISTED);
  }

  @Test
  void remembersWhyAResultIsRefused() {
    sharing.published(1, 100, SubmissionState.TAKEN);
    sharing
        .getServer()
        .answerStatus(idOf(1), new RunCheck(CheckState.REFUSED, RefusalReason.VALUE_DIFFERS));

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state, Submission::reason)
        .containsExactly(tuple(SubmissionState.REFUSED, "VALUE_DIFFERS"));
  }

  @ParameterizedTest
  @EnumSource(names = {"LISTED", "REFUSED", "UNANSWERED"})
  void asksNothingWithoutAResultThatWaits(SubmissionState state) {
    sharing.published(1, 100, state);

    sharing.refresh();

    assertThat(sharing.getServer().getRequests()).isEmpty();
  }

  @Test
  void asksAboutAResultOfWhichItIsNotKnownWhetherItArrived() {
    sharing.published(1, 100, SubmissionState.UNCONFIRMED);

    sharing.refresh();

    assertThat(sharing.getServer().getRequests()).containsExactly("status " + idOf(1));
  }

  @Test
  void saysThatItIsNoLongerKnownLongAfter() {
    sharing.published(1, 100, SubmissionState.TAKEN, TEN_YEARS, TODAY.minusDays(36));

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.UNANSWERED);
  }

  @Test
  void waitsThirtyFiveDaysForAnAnswer() {
    sharing.published(1, 100, SubmissionState.TAKEN, TEN_YEARS, TODAY.minusDays(35));

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.TAKEN);
  }

  @ParameterizedTest
  @EnumSource(names = {"UNKNOWN", "OFFLINE"})
  void keepsTheStateWithoutAnAnswerThatCounts(CheckState state) {
    sharing.published(1, 100, SubmissionState.TAKEN, TEN_YEARS, TODAY.minusDays(36));
    sharing.getServer().answerStatus(idOf(1), new RunCheck(state, null));

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.TAKEN);
  }

  @Test
  void asksAboutTwentyAtMost() {
    for (int number = 1; number <= 25; number++) {
      sharing.published(number, number, SubmissionState.TAKEN);
    }

    sharing.refresh();

    assertThat(sharing.getServer().getRequests()).hasSize(20);
  }

  @Test
  void asksNoFurtherAfterTheServerCouldNotBeReached() {
    sharing.published(1, 100, SubmissionState.TAKEN);
    sharing.published(2, 200, SubmissionState.TAKEN);
    sharing.getServer().setOtherwise(new RunCheck(CheckState.OFFLINE, null));

    sharing.refresh();

    assertThat(sharing.getServer().getRequests()).hasSize(1);
  }
}
