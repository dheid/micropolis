package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.junit.jupiter.api.Test;

class DialogAdaptersTest {
  private final DialogHost host = new DialogHost();
  private final ComposePromptDialog prompt =
      new ComposePromptDialog(host, GuiStrings.STRINGS, () -> InterfaceTheme.LIGHT, 1);
  private final PromptSpec shutdown = new PromptSpecs(GuiStrings.STRINGS).shutdown();

  private void closeTheDialog() {
    host.dialogs().getFirst().closeRequested();
  }

  @Test
  void asksInADialogOfTheGame() {
    prompt.ask(shutdown);

    assertThat(host.dialogs()).hasSize(1);
  }

  @Test
  void closingThePromptChoosesItsCancelButton() {
    CompletionStage<Integer> answer = prompt.ask(shutdown);

    closeTheDialog();

    assertThat(answer).isCompletedWithValue(shutdown.cancelButton());
  }

  @Test
  void closingTheSampleCitiesChoosesNone() {
    CompletionStage<Optional<SampleCity>> chosen =
        new ComposeUserPrompts(host, prompt, () -> InterfaceTheme.LIGHT, 1).chooseSampleCity();

    closeTheDialog();

    assertThat(chosen).isCompletedWithValue(Optional.empty());
  }

  @Test
  void closingTheScenariosChoosesNone() {
    CompletionStage<Optional<Scenario>> chosen =
        ScenarioDialog.choose(host, () -> InterfaceTheme.LIGHT, 1);

    closeTheDialog();

    assertThat(chosen).isCompletedWithValue(Optional.empty());
  }
}
