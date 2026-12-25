package micropolisj.presentation.client.score.listing;

import static micropolisj.presentation.client.score.listing.Results.TEN_YEARS;
import static micropolisj.presentation.client.score.listing.Results.entry;
import static micropolisj.presentation.client.score.listing.Results.founded;
import static micropolisj.presentation.client.score.listing.Results.shown;
import static micropolisj.presentation.client.score.listing.Results.text;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the details list the aids of a result. */
class ResultAidsTest {

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private static List<String> aidsOf(ScoreEntry entry) {
    return shown(founded(1), entry).view().details().orElseThrow().aids();
  }

  private static List<String> aidsOf(RunFacts facts) {
    return aidsOf(Facts.result(TEN_YEARS, 1, 900, List.of(), facts));
  }

  @Test
  void listsTheAidsInWords() {
    assertThat(aidsOf(Facts.full(0, Set.of(RunAid.CHANGED_RULES, RunAid.WENT_BACK))))
        .containsExactly("Went Back in Time", "Changed Rules");
  }

  @Test
  void hasAWordForEveryAid() {
    assertThat(RunAid.values())
        .allSatisfy(aid -> assertThat(text("highscore.aid." + aid.name())).isNotBlank());
  }

  @Test
  void saysThatThereWereNoAids() {
    assertThat(aidsOf(entry(TEN_YEARS, 1, 900, 25))).containsExactly("Without Aids");
  }

  @Test
  void saysWithAidsWhereTheirNamesAreUnknown() {
    ScoreBoard aided = Results.CLASSIC_TEN_YEARS;

    assertThat(aidsOf(entry(aided, 1, 900, 25))).containsExactly("With Aids");
  }
}
