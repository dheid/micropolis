package micropolisj.presentation.client.score.announcing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.OptionalInt;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What is said about a lost scenario. */
class LostScenarioWordingTest {

  private final Locale before = Locale.getDefault();

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  private static String lost(int points, OptionalInt bestWin) {
    ScoreBoard board =
        new ScoreBoard(
            ScoreCategory.SCENARIO,
            Scenario.TOKYO.getKey(),
            GameMode.MODERN,
            1,
            /* aided= */ false);
    return ResultWording.lost(board, points, bestWin);
  }

  @Test
  void saysThePointsOfALostScenarioWithoutAnEarlierWin() {
    assertThat(lost(350, OptionalInt.empty()))
        .endsWith(": You finished with 350 points. Only a won scenario enters the highscores.");
  }

  @Test
  void saysHowFarALostScenarioStayedBehindTheBestWin() {
    assertThat(lost(350, OptionalInt.of(400)))
        .endsWith(": You finished with 350 points, 50 points fewer than your best win.");
  }

  @Test
  void saysThatALostScenarioHadMorePointsThanTheBestWin() {
    assertThat(lost(450, OptionalInt.of(400)))
        .endsWith(": You finished with 450 points, 50 points more than your best win.");
  }

  @Test
  void saysThatALostScenarioHadAsManyPointsAsTheBestWin() {
    assertThat(lost(400, OptionalInt.of(400)))
        .endsWith(": You finished with 400 points, as many as your best win.");
  }
}
