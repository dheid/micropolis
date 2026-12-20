package micropolisj.presentation.client.prompt;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

class DialogDestructionPromptsTest {

  @Test
  void confirmsADisaster() {
    assertThat(
            new DialogDestructionPrompts(spec -> completedStage(0)).confirmDisaster(Disaster.FIRE))
        .isCompletedWithValue(true);
  }

  @Test
  void confirmsTheReturnToAMoment() {
    assertThat(new DialogDestructionPrompts(spec -> completedStage(0)).confirmTimeTravel())
        .isCompletedWithValue(true);
  }

  @Test
  void cancelsADemolition() {
    assertThat(new DialogDestructionPrompts(spec -> completedStage(1)).confirmDemolition())
        .isCompletedWithValue(false);
  }
}
