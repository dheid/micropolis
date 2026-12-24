package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.budget.BudgetForm;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonAccounts;
import micropolisj.presentation.client.tutorial.LessonCity;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.StepCondition;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.dialog.DialogHost;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** The budget window, and what the tutorial hears of it. */
@NullMarked
class BudgetWindowTest {
  private final City city = new City(new Random(1));
  private final Tutorial tutorial = new Tutorial();
  private final DialogHost host = new DialogHost();
  private final ImmediateQuestions pause = new ImmediateQuestions();
  private final BudgetWindow budget =
      new BudgetWindow(
          pause,
          host,
          () -> BudgetForm.from(city.getBudget(), city.getBudgetNumbers(), city.getSettings()),
          () -> InterfaceTheme.LIGHT,
          1,
          tutorial,
          new RecordedCrowd(city).getReactions());
  private final AtomicInteger looks = new AtomicInteger();

  private void startAStepAboutTheBudget() {
    city.getSettings().setMode(GameMode.MODERN);
    StepCondition opened =
        readings -> {
          looks.incrementAndGet();
          return readings.hasDone(PlayerAction.OPENED_BUDGET);
        };
    tutorial.start(
        new Lesson("budget", List.of(new LessonStep("budget.step", null, opened, List.of()))),
        new LessonCity(
            city.getCityMap(),
            city.getZoneQuery(),
            city.getPopulation(),
            city.getBudget()::getTotalFunds,
            city.getSimulation().time()::getCityTime,
            city.getSettings()::getOptions,
            city.getCityEvents(),
            city.getMapSource().overlays(),
            new LessonAccounts(
                city.getBudgetNumbers(), city.getBudget(), city.getBudget().getLoan())));
  }

  private boolean isStepDone() {
    return tutorial.getStep().orElseThrow().completed();
  }

  @Test
  void showsTheBudgetThatIsDueInADialog() {
    budget.showDue();

    assertThat(host.dialogs()).hasSize(1);
  }

  @Test
  void haltsTheGameMeanwhile() {
    budget.view();

    assertThat(pause.getQuestions()).isEqualTo(1);
  }

  @Test
  void tellsTheTutorialThatThePlayerOpenedIt() {
    startAStepAboutTheBudget();

    budget.view();

    assertThat(isStepDone()).isTrue();
  }

  @Test
  void takesTheBudgetThatIsDueForNoActionOfThePlayer() {
    startAStepAboutTheBudget();

    budget.showDue();

    assertThat(isStepDone()).isFalse();
  }

  @Test
  void haveTheTutorialLookAgainOnceItIsClosed() {
    startAStepAboutTheBudget();
    budget.showDue();

    host.dialogs().getFirst().closeRequested();

    assertThat(looks).hasValue(2);
  }
}
