package micropolisj;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.GraphicsEnvironment;
import org.junit.jupiter.api.Test;

class HeadlessTestRunTest {

  @Test
  void testsRunWithoutADisplay() {
    assertThat(GraphicsEnvironment.isHeadless()).isTrue();
  }
}
