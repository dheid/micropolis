package micropolisj.presentation.window;

import static micropolisj.presentation.compose.ScenarioDialogKt.chooseScenario;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.compose.dialog.DialogHost;

/**
 * Shows the scenarios as composables in a dialog of the game; an untested adapter like the other
 * dialog hosts (AGENTS.md 5.4a).
 */
final class ScenarioDialog {

  private ScenarioDialog() {}

  /**
   * Lets the player pick a scenario in a dialog of {@code host}, at the interface size {@code
   * zoom}; empty if they leave.
   */
  static CompletionStage<Optional<Scenario>> choose(
      DialogHost host, Supplier<InterfaceTheme> theme, float zoom) {
    return chooseScenario(host, theme.get(), zoom).thenApply(Optional::ofNullable);
  }
}
