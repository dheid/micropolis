package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class ZoneBlinkerTest {
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<CityLocation> repainted = new ArrayList<>();
  private final ZoneBlinker blinker = new ZoneBlinker(scheduler, repainted::add);

  private void blinkOnce() {
    blinker.start();
    blinker.unpowered(1, 2);
    scheduler.elapse();
  }

  @Test
  void switchesTheBoltOn() {
    blinkOnce();

    assertThat(blinker.isOn()).isTrue();
  }

  @Test
  void repaintsUnpoweredZones() {
    blinkOnce();

    assertThat(repainted).containsExactly(new CityLocation(1, 2));
  }

  @Test
  void forgetsZonesUntilTheyArePaintedAgain() {
    blinkOnce();
    scheduler.elapse();

    assertThat(repainted).hasSize(1);
  }

  @Test
  void stoppingCancelsTheTask() {
    blinker.start();
    blinker.stop();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void runsNoTimerWhilePaused() {
    blinker.start();
    blinker.pause();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void showsTheBoltSteadilyWhilePaused() {
    blinkOnce();
    blinker.unpowered(1, 2);
    scheduler.elapse();
    blinker.pause();

    assertThat(blinker.isOn()).isTrue();
  }

  @Test
  void doesNotStartWhilePaused() {
    blinker.pause();
    blinker.start();

    assertThat(scheduler.activeTasks()).isZero();
  }

  @Test
  void blinksAgainAfterResuming() {
    blinker.start();
    blinker.pause();
    blinker.resume();

    assertThat(scheduler.activeTasks()).isOne();
  }
}
