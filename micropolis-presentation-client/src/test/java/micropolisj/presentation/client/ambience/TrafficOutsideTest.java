package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** The traffic just outside the view, which is heard as a hum. */
class TrafficOutsideTest {
  private static final int DENSE_TRAFFIC = 144;
  private static final int CLOSE = 48;
  private static final String HUM = "city-hum";

  private final AmbienceStage stage = new AmbienceStage();

  private Map<String, Float> loops() {
    stage.begin();
    return stage.getOutput().getLoops();
  }

  @Test
  void hearsTheHumOfTheTrafficBeyondTheView() {
    stage.getCity().build(DENSE_TRAFFIC, 40, 50);

    assertThat(loops()).containsKey(HUM);
  }

  @Test
  void hearsItCloseUpToo() {
    stage.getCity().build(DENSE_TRAFFIC, 14, 24);
    stage.zoomTo(CLOSE);

    assertThat(loops()).containsKey(HUM);
  }

  @Test
  void hearsNoHumOfTrafficFarBeyondTheView() {
    stage.getCity().build(DENSE_TRAFFIC, 70, 80);

    assertThat(loops()).doesNotContainKey(HUM);
  }
}
