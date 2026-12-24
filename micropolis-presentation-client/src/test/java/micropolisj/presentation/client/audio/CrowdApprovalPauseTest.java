package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CrowdApprovalPauseTest {
  private static final String CHEER = "crowd-cheer-small";
  private static final String BOO = "crowd-boo-small";

  private final CrowdFixture fixture = new CrowdFixture();

  private void cheerAtWeekTen() {
    fixture.approve(50, 0);
    fixture.approve(80, 10);
  }

  @Test
  void keepsSilentForLessThanAYear() {
    cheerAtWeekTen();

    fixture.approve(10, 57);

    assertThat(fixture.played()).containsExactly(CHEER);
  }

  @Test
  void reactsAgainAfterAYear() {
    cheerAtWeekTen();

    fixture.approve(10, 58);

    assertThat(fixture.played()).containsExactly(CHEER, BOO);
  }

  @Test
  void doesNotHoldBackTheTaxes() {
    cheerAtWeekTen();

    fixture.tax(7, 12);

    assertThat(fixture.played()).containsExactly(CHEER, BOO);
  }

  @Test
  void startsAnewWithAnotherCity() {
    cheerAtWeekTen();

    fixture.getCrowd().cityReplaced();
    fixture.approve(10, 11);

    assertThat(fixture.played()).containsExactly(CHEER);
  }

  @Test
  void reactsInAnotherCityWithoutWaiting() {
    cheerAtWeekTen();

    fixture.getCrowd().cityReplaced();
    fixture.approve(50, 11);
    fixture.approve(10, 12);

    assertThat(fixture.played()).containsExactly(CHEER, BOO);
  }
}
