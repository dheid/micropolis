package micropolisj.presentation.client.score.comparing;

import static micropolisj.presentation.client.score.comparing.Comparing.local;
import static micropolisj.presentation.client.score.comparing.Lists.entry;
import static micropolisj.presentation.client.score.comparing.Lists.list;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.presentation.client.score.listing.DetailRow;
import micropolisj.presentation.client.score.reading.OwnStanding;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The facts of the marked row. */
class OnlineDetailsTest {

  private final Comparing comparing = new Comparing();

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private OnlineDetails markedAt(int row) {
    comparing.getScores().add(local(1, 500));
    OnlineModel model = comparing.shown();
    comparing
        .getReader()
        .answer(
            list(
                1,
                new OwnStanding(500, 2, 2, null, null, /* listed= */ false),
                entry(1, 900),
                Lists.unlistedOwn()));
    model.select(row);
    return model.view().details().orElseThrow();
  }

  @Test
  void namesWhoseRunItIs() {
    assertThat(markedAt(0).title()).isEqualTo("Cheerful Garden 1001");
  }

  @Test
  void tellsCountryDayPlatformAndVersion() {
    assertThat(markedAt(0).rows())
        .contains(
            new DetailRow("Country", "Germany"),
            new DetailRow("Date", "Jan 4, 2027"),
            new DetailRow("Played On", "Android"),
            new DetailRow("Game Version", "3.12.0"));
  }

  @Test
  void tellsTheFactsOfTheRun() {
    assertThat(markedAt(0).rows()).contains(new DetailRow("City Score", "640"));
  }

  @Test
  void tellsTheCityOfTheOwnResult() {
    assertThat(markedAt(1).rows()).startsWith(new DetailRow("City", "City 1"));
  }

  @Test
  void hasNoneWhileThereAreNoRows() {
    assertThat(comparing.shown().view().details()).isEmpty();
  }
}
