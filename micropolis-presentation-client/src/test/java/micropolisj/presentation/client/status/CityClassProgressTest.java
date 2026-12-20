package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** How far the city is from its next class. */
class CityClassProgressTest {
  @BeforeAll
  static void speakEnglish() {
    Locale.setDefault(Locale.US);
  }

  @Test
  void namesTheNextClass() {
    assertThat(CityClassProgress.towardsNext(3, 95_801))
        .get()
        .extracting(CityClassProgress::label)
        .isEqualTo("To Metropolis");
  }

  @Test
  void countsTheMissingResidents() {
    assertThat(CityClassProgress.towardsNext(3, 95_801))
        .get()
        .extracting(CityClassProgress::value)
        .isEqualTo("4,200 more");
  }

  @Test
  void saysTheWholeSentence() {
    assertThat(CityClassProgress.towardsNext(3, 95_801))
        .get()
        .extracting(CityClassProgress::description)
        .isEqualTo("4,200 more residents to Metropolis.");
  }

  @Test
  void measuresTheWayBetweenTheTwoLimits() {
    assertThat(CityClassProgress.towardsNext(3, 75_001))
        .get()
        .extracting(CityClassProgress::share)
        .isEqualTo(0.5f);
  }

  @Test
  void saysThatAClassIsReachedBeforeTheRankFollows() {
    assertThat(CityClassProgress.towardsNext(3, 105_080))
        .get()
        .extracting(CityClassProgress::value)
        .isEqualTo("reached");
  }

  @Test
  void namesTheClassThatThePopulationReached() {
    assertThat(CityClassProgress.towardsNext(3, 105_080))
        .get()
        .extracting(CityClassProgress::label)
        .isEqualTo("Metropolis");
  }

  @Test
  void hasNoTargetAtTheHighestClass() {
    assertThat(CityClassProgress.towardsNext(5, 600_000)).isEmpty();
  }

  @Test
  void hasNothingToShowWithoutResidents() {
    assertThat(CityClassProgress.towardsNext(3, 0)).isEmpty();
  }
}
