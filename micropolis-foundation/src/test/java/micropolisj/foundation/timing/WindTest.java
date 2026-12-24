package micropolisj.foundation.timing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WindTest {

  @Test
  void blowsEastInTheFirstWeek() {
    assertThat(Wind.blowingAt(0)).isEqualTo(WindDirection.EAST);
  }

  @Test
  void blowsNorthInApril() {
    assertThat(Wind.blowingAt(12)).isEqualTo(WindDirection.NORTH);
  }

  @Test
  void blowsWestInJune() {
    assertThat(Wind.blowingAt(20)).isEqualTo(WindDirection.WEST);
  }

  @Test
  void blowsSouthInAugust() {
    assertThat(Wind.blowingAt(28)).isEqualTo(WindDirection.SOUTH);
  }

  @Test
  void blowsEastAtTheEndOfTheYear() {
    assertThat(Wind.blowingAt(47)).isEqualTo(WindDirection.EAST);
  }

  @Test
  void startsOverInTheNextYear() {
    assertThat(Wind.blowingAt(48)).isEqualTo(WindDirection.EAST);
  }

  @Test
  void treatsNegativeTimeAsTheFirstWeek() {
    assertThat(Wind.blowingAt(-24)).isEqualTo(WindDirection.EAST);
  }
}
