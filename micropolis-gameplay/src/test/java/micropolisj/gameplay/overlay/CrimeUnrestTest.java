package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CrimeUnrestTest {

  @Test
  void dividesTheUnemploymentRating() {
    assertThat(CrimeUnrest.forRating(80)).isEqualTo(10);
  }

  @Test
  void isNeverNegativeWhenJobsExceedTheResidents() {
    assertThat(CrimeUnrest.forRating(-120)).isZero();
  }

  @Test
  void reachesAtMost31() {
    assertThat(CrimeUnrest.forRating(255)).isEqualTo(31);
  }
}
