package micropolisj.presentation.client.score.sector;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The words of the row of a challenge. */
class TargetTextTest {

  private final Locale before = Locale.getDefault();

  @BeforeEach
  void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreTheLanguage() {
    Locale.setDefault(before);
  }

  @Test
  void saysThePointsToTheTarget() {
    assertThat(new TargetPoints(8300).text()).isEqualTo("8,300 points to the target");
  }

  @Test
  void saysThatThePointsAreEnoughSoFar() {
    assertThat(new TargetPoints(0).text()).isEqualTo("Enough points for the target so far");
  }

  @Test
  void saysTheTimeThatIsLeft() {
    assertThat(new TargetWeeks(100).text())
        .isEqualTo("2 years and 4 weeks left to the target week");
  }

  @Test
  void headsTheRowOfPointsAsAChallenge() {
    assertThat(new TargetPoints(8300).label()).isEqualTo("Challenge");
  }

  @Test
  void headsTheRowOfARaceAsAChallenge() {
    assertThat(new TargetWeeks(100).label()).isEqualTo("Challenge");
  }
}
