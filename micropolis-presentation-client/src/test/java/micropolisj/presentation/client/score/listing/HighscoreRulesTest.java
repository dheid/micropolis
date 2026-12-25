package micropolisj.presentation.client.score.listing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Locale;
import micropolisj.gameplay.run.RunAid;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The rules the window and the manual state: eight sentences that name every aid and every
 * category.
 */
class HighscoreRulesTest {

  @BeforeEach
  void english() {
    Locale.setDefault(Locale.US);
  }

  private static String sentences() {
    return String.join("\n", HighscoreRules.sentences());
  }

  @Test
  void hasEightSentences() {
    assertThat(HighscoreRules.sentences()).hasSize(8);
  }

  @Test
  void givesTheFormulaWithItsRatingAndAnExample() {
    assertThat(HighscoreRules.sentences().get(0))
        .contains("divided by 1,000")
        .contains("3,000 points");
  }

  @Test
  void countsTheWeeklyMapAfterItsTenYears() {
    assertThat(HighscoreRules.sentences().get(2)).contains("after 10 years");
  }

  @Test
  void hasAWordForEveryAidAndNamesItInTheRules() {
    assertThat(Arrays.stream(RunAid.values()).map(HighscoreRules::aidName).toList())
        .allMatch(name -> !name.isBlank() && sentences().contains(name));
  }

  @Test
  void hasAWordForEveryCategoryAndNamesItInTheRules() {
    assertThat(Arrays.stream(ScoreCategory.values()).map(HighscoreRules::categoryName).toList())
        .allMatch(name -> !name.isBlank() && sentences().contains(name));
  }
}
