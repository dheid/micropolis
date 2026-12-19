package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IntegratedGraphicsTest {

  private final Properties properties = new Properties();

  @Test
  void asksSkikoForTheIntegratedGpu() {
    IntegratedGraphics.prefer(properties);

    assertThat(properties).containsOnly(Map.entry("skiko.gpu.priority", "integrated"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"skiko.gpu.priority", "skiko.metal.gpu.priority", "skiko.directx.gpu.priority"})
  void keepsTheChoiceOfThePlayer(String chosen) {
    properties.setProperty(chosen, "discrete");

    IntegratedGraphics.prefer(properties);

    assertThat(properties).containsOnly(Map.entry(chosen, "discrete"));
  }
}
