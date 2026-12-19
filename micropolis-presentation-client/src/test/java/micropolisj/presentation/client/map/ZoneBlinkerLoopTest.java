package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class ZoneBlinkerLoopTest {
  private static final int NORMAL_PERIOD = 125;
  private static final int SLOW_PERIOD = 625;
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<CityLocation> repainted = new ArrayList<>();
  private final ZoneBlinker blinker = new ZoneBlinker(scheduler, repainted::add);

  private void tick(int times) {
    for (int i = 0; i < times; i++) {
      blinker.unpowered(1, 2);
      blinker.tick();
    }
  }

  @Test
  void aFastLoopTakesOverTheTimer() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void blinksAfterHalfASecondOfTicks() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);
    tick(4);

    assertThat(blinker.isOn()).isTrue();
  }

  @Test
  void doesNotBlinkBeforeHalfASecond() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);
    tick(3);

    assertThat(blinker.isOn()).isFalse();
  }

  @Test
  void blinksOffAgainAfterAnotherHalfSecond() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);
    tick(8);

    assertThat(blinker.isOn()).isFalse();
  }

  @Test
  void aSlowLoopLeavesTheTimerToTheBlinker() {
    blinker.start();
    blinker.driveBy(SLOW_PERIOD);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void ticksOfASlowLoopDoNotBlink() {
    blinker.start();
    blinker.driveBy(SLOW_PERIOD);
    tick(2);

    assertThat(blinker.isOn()).isFalse();
  }

  @Test
  void aStoppedLoopGivesTheTimerBack() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);
    blinker.driveBy(0);

    assertThat(scheduler.activeTasks()).isOne();
  }

  @Test
  void resumingWhileDrivenStartsNoTimer() {
    blinker.start();
    blinker.driveBy(NORMAL_PERIOD);
    blinker.pause();
    blinker.resume();

    assertThat(scheduler.activeTasks()).isZero();
  }
}
