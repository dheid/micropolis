package micropolisj.presentation.client.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ScenarioCardDisplayTest {
  private final ScenarioCardDisplay display = new ScenarioCardDisplay();
  private final AtomicInteger calls = new AtomicInteger();

  @Test
  void foldsTheCardAway() {
    display.toggleFold();

    assertThat(display.isFolded()).isTrue();
  }

  @Test
  void tellsAboutAFold() {
    display.subscribe(calls::incrementAndGet);
    display.toggleFold();

    assertThat(calls).hasValue(1);
  }

  @Test
  void staysSilentWhenTheSwitchStaysAsItIs() {
    display.subscribe(calls::incrementAndGet);
    display.showInClassic(false);

    assertThat(calls).hasValue(0);
  }
}
