package micropolisj.testing;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.ref.Reference;
import java.time.Duration;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

@NullMarked
class ReleaseProbeTest {

  @Test
  void detectsAReleasedObject() {
    assertThat(new ReleaseProbe(new Object()).isReleased()).isTrue();
  }

  @Test
  void detectsARetainedObject() {
    Object retained = new Object();

    try {
      assertThat(new ReleaseProbe(retained).isReleased(Duration.ofMillis(200))).isFalse();
    } finally {
      Reference.reachabilityFence(retained);
    }
  }
}
