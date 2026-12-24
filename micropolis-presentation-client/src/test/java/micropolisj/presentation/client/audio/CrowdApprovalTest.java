package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrowdApprovalTest {
  private final CrowdFixture fixture = new CrowdFixture();

  @ParameterizedTest
  @CsvSource({"76, crowd-cheer-small", "24, crowd-boo-small"})
  void reactsToApprovalBeyondAThreshold(int approval, String sound) {
    fixture.approve(50, 0);

    fixture.approve(approval, 48);

    assertThat(fixture.played()).containsExactly(sound);
  }

  @ParameterizedTest
  @CsvSource({"75", "25"})
  void isSilentAtAThreshold(int approval) {
    fixture.approve(50, 0);

    fixture.approve(approval, 48);

    assertThat(fixture.played()).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"90", "10"})
  void takesTheFirstApprovalAsTheStartingPoint(int approval) {
    fixture.approve(approval, 0);
    fixture.approve(approval, 96);

    assertThat(fixture.played()).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"76, 66", "24, 34"})
  void staysSilentWithoutTenPointsOnTheOtherSide(int beyond, int back) {
    fixture.approve(50, 0);
    fixture.approve(beyond, 48);

    fixture.approve(back, 96);
    fixture.approve(beyond, 144);

    assertThat(fixture.getCues()).hasSize(1);
  }

  @ParameterizedTest
  @CsvSource({"76, 65", "24, 35"})
  void reactsAgainAfterTenPointsOnTheOtherSide(int beyond, int back) {
    fixture.approve(50, 0);
    fixture.approve(beyond, 48);

    fixture.approve(back, 96);
    fixture.approve(beyond, 144);

    assertThat(fixture.getCues()).hasSize(2);
  }

  @Test
  void ignoresACityWhereNobodyWasAsked() {
    fixture.getMood().set(new CityMood(/* surveyed= */ false, 0, 0, 0, 7));
    fixture.getCrowd().stepped();

    fixture.approve(80, 48);

    assertThat(fixture.played()).isEmpty();
  }
}
