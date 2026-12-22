package micropolisj.presentation.client.prompt;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import java.util.ArrayList;
import java.util.List;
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
    assertThat(
            new DialogDestructionPrompts(spec -> completedStage(1))
                .confirmDemolition(new DemolitionWarning(0, /* undoable= */ false)))
        .isCompletedWithValue(false);
  }

  @Test
  void asksWithTheZonesOfTheWarning() {
    List<String> asked = new ArrayList<>();
    PromptDialog dialog =
        spec -> {
          asked.add(spec.message());
          return completedStage(1);
        };

    new DialogDestructionPrompts(dialog)
        .confirmDemolition(new DemolitionWarning(18, /* undoable= */ false));

    assertThat(asked).singleElement(STRING).contains("18");
  }
}
