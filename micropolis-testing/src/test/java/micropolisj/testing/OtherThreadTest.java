package micropolisj.testing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OtherThreadTest {

  @Test
  void runsTheTaskOnAnotherThread() {
    ThreadLocal<String> ownThread = ThreadLocal.withInitial(() -> "other");
    ownThread.set("test");

    assertThat(OtherThread.call(ownThread::get)).isEqualTo("other");
  }

  @Test
  void returnsTheResultOfTheTask() {
    String result = OtherThread.call(() -> "drawn");

    assertThat(result).isEqualTo("drawn");
  }
}
