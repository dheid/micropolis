package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;
import static micropolisj.presentation.compose.ScenarioDialogKt.chooseScenario;

import java.awt.Component;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.scenario.Scenario;

/**
 * Shows the scenarios as composables in a modal dialog until the window itself is Compose; an
 * untested adapter like the other dialog hosts (AGENTS.md 5.4a).
 */
final class ScenarioDialog {

  private ScenarioDialog() {}

  /**
   * Lets the player pick a scenario on top of {@code parent}, at the interface size {@code zoom};
   * empty if they leave.
   */
  static CompletionStage<Optional<Scenario>> choose(
      Component parent, Supplier<InterfaceTheme> theme, float zoom) {
    return completedStage(Optional.ofNullable(chooseScenario(parent, theme.get(), zoom)));
  }
}
