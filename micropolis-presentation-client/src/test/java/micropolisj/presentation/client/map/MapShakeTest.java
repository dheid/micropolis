package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.timing.FakeScheduler;
import org.junit.jupiter.api.Test;

class MapShakeTest {
  private final MapMotion motion = new MapMotion(new FakeScheduler(), zone -> {});

  @Test
  void movesTheRowsSidewaysInAnEarthquake() {
    motion.shake(3);

    assertThat(new int[] {motion.rowOffset(0), motion.rowOffset(2), motion.rowOffset(6)})
        .containsExactly(4, 4, 1);
  }

  @Test
  void keepsTheRowsInPlaceWithoutAnEarthquake() {
    assertThat(motion.rowOffset(5)).isZero();
  }

  @Test
  void doesNotShakeWithReducedMotion() {
    motion.setReducedMotion(true);

    motion.shake(3);

    assertThat(motion.rowOffset(0)).isZero();
  }

  @Test
  void tellsTheListenersAboutTheShake() {
    AtomicInteger calls = new AtomicInteger();
    motion.subscribe(calls::incrementAndGet);

    motion.shake(1);

    assertThat(calls).hasValue(1);
  }
}
