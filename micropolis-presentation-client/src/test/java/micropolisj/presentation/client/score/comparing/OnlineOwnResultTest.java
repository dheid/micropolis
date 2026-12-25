package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Comparing.publicationId;
import static micropolisj.presentation.client.score.comparing.Comparing.submission;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.reading.OwnResult;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The result of the player that a list is asked about. */
class OnlineOwnResultTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void asksAboutTheBestResultOfTheBoard() {
    comparing.getScores().add(local(1, 500));
    comparing.getScores().add(local(2, 700));
    comparing.shown();

    assertThat(comparing.getReader().last().own()).extracting(OwnResult::value).isEqualTo(700);
  }

  @Test
  void findsItByEveryPublicationThatMayBeInTheList() {
    comparing.getScores().add(local(1, 500));
    int number = 0;
    for (SubmissionState state : SubmissionState.values()) {
      number++;
      comparing.getScores().getSubmissions().keep(submission(1, 500, number, state));
    }
    comparing.shown();

    // all but the refused one, which is the fourth state
    assertThat(comparing.getReader().last().own())
        .extracting("ids")
        .asInstanceOf(InstanceOfAssertFactories.ITERABLE)
        .containsExactlyInAnyOrder(
            publicationId(1),
            publicationId(2),
            publicationId(3),
            publicationId(5),
            publicationId(6));
  }

  @Test
  void asksAboutNoResultWithoutOne() {
    comparing.shown();

    assertThat(comparing.getReader().last().own()).isNull();
  }
}
