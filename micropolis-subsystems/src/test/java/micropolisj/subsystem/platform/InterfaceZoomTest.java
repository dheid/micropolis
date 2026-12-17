package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The zoom that the interface size adds to the look. */
class InterfaceZoomTest {

  @AfterEach
  void resetTheZoom() {
    InterfaceLook.zoom(1f);
  }

  @Test
  void reportsTheFactorSetByZoom() {
    InterfaceLook.zoom(1.5f);

    assertThat(InterfaceLook.zoomFactor()).isEqualTo(1.5f);
  }
}
