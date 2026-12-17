package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

class DialogDestructionPromptsTest {

  @Test
  void confirmsADisaster() {
    assertThat(new DialogDestructionPrompts(spec -> 0).confirmDisaster(Disaster.FIRE)).isTrue();
  }

  @Test
  void cancelsADemolition() {
    assertThat(new DialogDestructionPrompts(spec -> 1).confirmDemolition()).isFalse();
  }
}
