package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.FlatSystemProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ReducedMotionLookTest {

  @AfterEach
  void animateAgain() {
    InterfaceLook.reduceMotion(false);
  }

  @Test
  void stopsTheAnimationsOfTheLook() {
    InterfaceLook.reduceMotion(true);

    assertThat(System.getProperty(FlatSystemProperties.ANIMATION)).isEqualTo("false");
  }
}
