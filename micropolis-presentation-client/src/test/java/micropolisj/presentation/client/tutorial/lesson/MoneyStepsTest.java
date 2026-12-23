package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import micropolisj.presentation.client.budget.LoanModel;
import micropolisj.presentation.client.tutorial.PlayerAction;
import org.junit.jupiter.api.Test;

/** The money lesson played from the first step to the last. */
class MoneyStepsTest {
  private final PlayedLesson lesson = new PlayedLesson(MoneyLesson.PREPARED, 1);

  private final Map<String, Consumer<PlayedLesson>> actions =
      Map.of(
          "budget", played -> played.report(PlayerAction.OPENED_BUDGET),
          "balance", played -> played.inBudget(city -> city.getBudget().chooseCityTax(9)),
          "year", played -> played.waitFor(2 * PlayedLesson.WEEKS_A_YEAR),
          "borrow",
              played -> played.inBudget(city -> city.getBudget().getLoan().borrow(LoanModel.STEP)),
          "repay",
              played -> played.inBudget(city -> city.getBudget().getLoan().repay(LoanModel.STEP)),
          "evaluation", played -> played.report(PlayerAction.OPENED_EVALUATION));

  @Test
  void completesEveryStepByWhatItAsksFor() {
    List<String> unfinished = new ArrayList<>();
    do {
      String step = lesson.step();
      actions.getOrDefault(step, played -> {}).accept(lesson);
      if (!lesson.isDone()) {
        unfinished.add(step);
      }
    } while (lesson.goesOn());

    assertThat(unfinished).isEmpty();
  }

  @Test
  void doesNotCountWhatACityWithoutMoneyFailsToPayAsSaved() {
    lesson.skipTo("balance");

    lesson.inBudget(city -> city.getBudget().setTotalFunds(0));

    assertThat(lesson.isDone()).isFalse();
  }

  @Test
  void leavesBorrowingOpenUntilTheCityOwesSomething() {
    lesson.skipTo("borrow");

    assertThat(lesson.isDone()).isFalse();
  }

  @Test
  void saysWhatToDoWhenTheFundsAreBelowTheDebt() {
    lesson.skipTo("borrow");
    lesson.inBudget(city -> city.getBudget().getLoan().borrow(LoanModel.STEP));
    lesson.goesOn();

    lesson.inBudget(city -> city.getBudget().setTotalFunds(0));

    assertThat(lesson.textKey()).isEqualTo("tutorial.money.recovery.short");
  }
}
