package micropolisj.presentation.window;

import static micropolisj.presentation.compose.budget.BudgetDialogKt.showBudgetDialog;

import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.dialog.DialogHost;

/** The budget window: the game shows it when the budget is due, the player when they ask for it. */
@RequiredArgsConstructor
final class BudgetWindow {
  private final SimulationPause pause;
  private final DialogHost dialogs;
  private final Supplier<BudgetForm> form;
  private final Supplier<InterfaceTheme> theme;
  private final float zoom;
  private final Tutorial tutorial;

  /** Shows the budget that is due, while the simulation waits. */
  void showDue() {
    pause
        .pausedUntil(() -> showBudgetDialog(dialogs, form.get(), theme.get(), zoom))
        // a loan may have filled the funds that a step of the tutorial waits for
        .thenRun(tutorial::cityChanged);
  }

  /** Shows it because the player wants to look at it. */
  void view() {
    tutorial.playerDid(PlayerAction.OPENED_BUDGET);
    showDue();
  }
}
