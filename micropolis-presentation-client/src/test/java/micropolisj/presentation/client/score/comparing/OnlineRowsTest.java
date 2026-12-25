package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Comparing.submission;
import static micropolisj.presentation.client.score.comparing.Lists.entry;
import static micropolisj.presentation.client.score.comparing.Lists.gap;
import static micropolisj.presentation.client.score.comparing.Lists.list;
import static micropolisj.presentation.client.score.comparing.Lists.listedOwn;
import static micropolisj.presentation.client.score.comparing.Lists.unlistedOwn;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.reading.OwnStanding;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The rows of a list and the result of the player in them. */
class OnlineRowsTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineModel unpublished() {
    comparing.getScores().add(local(1, 500));
    OnlineModel model = comparing.shown();
    comparing
        .getReader()
        .answer(
            list(
                40,
                new OwnStanding(500, 30, 41, 74, 11, /* listed= */ false),
                entry(1, 900),
                gap(),
                unlistedOwn(),
                entry(30, 490)));
    return model;
  }

  @Test
  void callsAResultThatWasNeverSentNotPublished() {
    assertThat(unpublished().view().rows())
        .extracting(OnlineRowText::name)
        .element(2)
        .isEqualTo("You (not published)");
  }

  @Test
  void callsAPublishedResultThatIsNotThereNotInThisList() {
    comparing.getScores().add(local(1, 500));
    comparing.getScores().getSubmissions().keep(submission(1, 500, 9, SubmissionState.TAKEN));
    OnlineModel model = comparing.shown();
    comparing
        .getReader()
        .answer(
            list(
                1,
                new OwnStanding(500, 2, 2, null, null, /* listed= */ false),
                entry(1, 900),
                unlistedOwn()));

    assertThat(model.view().rows().get(1).name()).isEqualTo("You (not in this list)");
  }

  @Test
  void givesAResultThatIsNotInTheListNoRank() {
    assertThat(unpublished().view().rows().get(2))
        .extracting("rank", "value", "date", "own")
        .containsExactly("", "500", "Dec 30, 2026", true);
  }

  @Test
  void callsTheListedResultYou() {
    comparing.getScores().add(local(1, 800));
    OnlineModel model = comparing.shown();
    comparing
        .getReader()
        .answer(
            list(
                2,
                new OwnStanding(800, 2, 2, null, 101, /* listed= */ true),
                entry(1, 900),
                listedOwn(2, 800)));

    assertThat(model.view().rows().get(1))
        .extracting("rank", "name", "country", "own")
        .containsExactly("2", "You", "Germany", true);
  }

  @Test
  void readsARowAsRankNameAndValue() {
    assertThat(unpublished().view().rows().getFirst().spoken())
        .isEqualTo("Place 1: Cheerful Garden 1001, 900, Germany, Jan 4, 2027");
  }

  @Test
  void marksWhereRowsAreLeftOut() {
    assertThat(unpublished().view().rows().get(1))
        .extracting("gap", "spoken")
        .containsExactly(true, "Other results in between");
  }

  @Test
  void headsTheValuesOfARaceAsTimes() {
    OnlineModel model = comparing.model();
    model.open(Comparing.RACE);

    assertThat(model.view().valueHeading()).isEqualTo("Time");
  }
}
