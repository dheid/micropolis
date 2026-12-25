package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the panel beside the list says about the marked result. */
class ResultDetailsTest {

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private static ResultDetails details(ScoreEntry... entries) {
    return shown(founded(1), entries).view().details().orElseThrow();
  }

  private static ResultDetails detailsOf(RunFacts facts) {
    return details(Facts.result(TEN_YEARS, 1, 900, List.of(), facts));
  }

  @Test
  void namesTheCity() {
    assertThat(details(entry(TEN_YEARS, 1, 900, 25)).city()).isEqualTo("City 1");
  }

  @Test
  void tellsTheFactsInAFixedOrder() {
    assertThat(detailsOf(Facts.full(3, Set.of())).rows())
        .containsExactly(
            new DetailRow("Date", "Dec 25, 2026"),
            new DetailRow("Population", "12,000"),
            new DetailRow("City Score", "640"),
            new DetailRow("Approval", "55%"),
            new DetailRow("Funds", "$3,000"),
            new DetailRow("Debt", "$0"),
            new DetailRow("Tax Rate", "7%"),
            new DetailRow("Worst Problem", "Traffic"),
            new DetailRow("Disasters", "At Least 3"),
            new DetailRow("Difficulty", "Medium"),
            new DetailRow("Game Mode", "Modern"),
            new DetailRow("Game Version", "3.11.0"));
  }

  @Test
  void leavesOutWhatAnOlderResultDoesNotKnow() {
    assertThat(details(entry(TEN_YEARS, 1, 900, 25)).rows())
        .extracting(DetailRow::label)
        .containsExactly("Date", "Difficulty", "Game Mode");
  }

  @Test
  void leavesOutAProblemOnlyANewerGameKnows() {
    RunFacts facts =
        new RunFacts(null, null, null, null, null, null, null, null, "SMOG", null, null);

    assertThat(detailsOf(facts).rows())
        .extracting(DetailRow::label)
        .doesNotContain("Worst Problem");
  }

  @Test
  void saysThatNoDisasterWasNoted() {
    assertThat(detailsOf(Facts.full(0, Set.of())).rows())
        .contains(new DetailRow("Disasters", "None Noted"));
  }
}
