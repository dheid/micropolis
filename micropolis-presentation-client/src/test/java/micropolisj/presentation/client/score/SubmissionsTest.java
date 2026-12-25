package micropolisj.presentation.client.score;

import static micropolisj.presentation.client.score.ScoreSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.ScoreSamples.entry;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SubmissionsTest {

  private static final String SECRET = "a".repeat(64);

  private static final Submission SUBMISSION =
      new Submission(
          1,
          TEN_YEARS,
          100,
          "11111111-2222-3333-4444-555555555555",
          SECRET,
          SubmissionState.UNCONFIRMED);

  @Test
  void findsTheUnconfirmedPublicationOfAResult() {
    Submissions submissions = new Submissions();
    submissions.keep(SUBMISSION);

    assertThat(submissions.unconfirmed(entry(1, 100))).contains(SUBMISSION);
  }

  @Test
  void findsNoneForABetterValueOfTheRun() {
    Submissions submissions = new Submissions();
    submissions.keep(SUBMISSION);

    assertThat(submissions.unconfirmed(entry(1, 101))).isEmpty();
  }

  @Test
  void findsNoneThatTheServerHas() {
    Submissions submissions = new Submissions();
    submissions.keep(SUBMISSION.taken());

    assertThat(submissions.unconfirmed(entry(1, 100))).isEmpty();
  }

  @Test
  void forgetsAPublication() {
    Submissions submissions = new Submissions();
    submissions.keep(SUBMISSION);

    submissions.forget(SUBMISSION);

    assertThat(submissions.all()).isEmpty();
  }

  @Test
  void neverShowsTheDeletionKeyAsText() {
    assertThat(SUBMISSION.toString()).doesNotContain(SECRET);
  }
}
