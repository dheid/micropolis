package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GlideClockTest {
  private static final long MILLI = 1_000_000L;

  private final GlideClock clock = new GlideClock();

  private void movedAt(long... millis) {
    for (long time : millis) {
      clock.moved(time * MILLI);
    }
  }

  @Test
  void isHalfWayInTheMiddleOfTheStep() {
    movedAt(0, 250);

    assertThat(clock.permilleAt(375 * MILLI)).isEqualTo(500);
  }

  @Test
  void isSettledWhenTheStepIsOver() {
    movedAt(0, 250);

    assertThat(clock.isSettled(500 * MILLI)).isTrue();
  }

  @Test
  void doesNotGlideAfterTheFirstMove() {
    movedAt(100);

    assertThat(clock.permilleAt(100 * MILLI)).isEqualTo(1000);
  }

  @Test
  void doesNotGlideBetweenStepsFasterThanAFrame() {
    movedAt(0, 10);

    assertThat(clock.permilleAt(11 * MILLI)).isEqualTo(1000);
  }

  @Test
  void takesAtMostTheStepOfTheSlowSpeed() {
    movedAt(0, 10_000);

    assertThat(clock.permilleAt(10_625 * MILLI)).isEqualTo(500);
  }

  @Test
  void startsAtTheLastPosition() {
    movedAt(0, 250);

    assertThat(clock.permilleAt(200 * MILLI)).isZero();
  }
}
