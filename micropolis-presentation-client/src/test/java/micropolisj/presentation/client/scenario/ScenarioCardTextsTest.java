package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.scenario.ScenarioGoal;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The words and the bar of the card of the running scenario. */
class ScenarioCardTextsTest {
  private static final Locale SYSTEM = Locale.getDefault();

  @BeforeAll
  static void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterAll
  static void speakAsBefore() {
    Locale.setDefault(SYSTEM);
  }

  private static ScenarioCardRow crime(int current, boolean met, int months) {
    return ScenarioCardTexts.rowOf(
        new ScenarioCard(ScenarioGoal.CRIME_UNDER_CONTROL, current, 60, met, months));
  }

  @Test
  void wordsGoalValueAndTarget() {
    assertThat(crime(120, /* met= */ false, 36))
        .extracting(ScenarioCardRow::goal, ScenarioCardRow::value, ScenarioCardRow::needed)
        .containsExactly(
            "Goal: bring the crime under control.", "Average Crime: 120", "Needed: fewer than 60");
  }

  @Test
  void wordsATargetToExceed() {
    assertThat(
            ScenarioCardTexts.rowOf(
                    new ScenarioCard(
                        ScenarioGoal.GROWN_TO_METROPOLIS, 102_000, 100_000, /* met= */ true, 3))
                .needed())
        .isEqualTo("Needed: more than 100,000");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {
        "1; 1 month left",
        "11; 11 months left",
        "12; 1 year left",
        "13; 1 year, 1 month left",
        "39; 3 years, 3 months left"
      })
  void wordsTheTimeLeft(int months, String expected) {
    assertThat(crime(120, /* met= */ false, months).time()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {"true; Goal reached today", "false; ''"})
  void saysInWordsWhetherTheGoalIsMet(boolean met, String expected) {
    assertThat(crime(50, met, 3).verdict()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"30, 0.25, 0.5", "120, 1.0, 0.5", "240, 1.0, 0.25"})
  void keepsTheTargetAsAMarkInsideTheBar(int current, float share, float mark) {
    assertThat(crime(current, /* met= */ false, 3))
        .extracting(ScenarioCardRow::share, ScenarioCardRow::mark)
        .containsExactly(share, mark);
  }

  @Test
  void speaksOneSentence() {
    assertThat(crime(50, /* met= */ true, 36).spoken())
        .isEqualTo(
            "Goal: bring the crime under control, Average Crime: 50, Needed: fewer than 60,"
                + " 3 years left, Goal reached today.");
  }
}
