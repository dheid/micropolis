package micropolisj.presentation.window;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.PointerAt;
import micropolisj.presentation.client.map.PointerButton;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.Lesson;
import micropolisj.presentation.client.tutorial.LessonAccounts;
import micropolisj.presentation.client.tutorial.LessonCity;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.PlayerAction;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.window.GameWindowParts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the main window reports to the tutorial, which the city does not store. */
class MainWindowTutorialTest {
  private final FakeGameWindow window = new FakeGameWindow();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final City city = new City(new Random(1));

  @BeforeEach
  void build() throws InterruptedException, InvocationTargetException {
    city.getSettings().setMode(GameMode.MODERN);
    // a right click asks about the tile instead of opening the menu of the tools
    settings.setOptions(settings.getOptions().withPieMenu(false));
    EventQueue.invokeAndWait(() -> new MainWindow(window, settings, 1, () -> city, status -> {}));
  }

  @AfterEach
  void minimize() throws InterruptedException, InvocationTargetException {
    EventQueue.invokeAndWait(() -> window.getEvents().minimizedChanged(true));
  }

  @Test
  void reportsAQuestionAboutAZone() throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = window.getParts();

    EventQueue.invokeAndWait(() -> {
      startLessonAskingFor(PlayerAction.ASKED_ABOUT_ZONE);
      city.getBudget().setTotalFunds(1000);
      CityLocation asked = parts.getMap().getState().getView().tileAt(10, 10);
      MicropolisTool.RESIDENTIAL
          .beginStroke(city.getToolTarget(), asked.getX(), asked.getY())
          .apply();
      checkNotNull(parts.getMap().getState().getInput())
          .pointer()
          .press(PointerButton.SECONDARY, new PointerAt(10, 10, /* control= */ false));
    });

    assertThat(isStepDone(parts.getTutorial())).isTrue();
  }

  @Test
  void reportsThatThePlayerMovedTheMap() throws InterruptedException, InvocationTargetException {
    GameWindowParts parts = window.getParts();

    EventQueue.invokeAndWait(() -> {
      startLessonAskingFor(PlayerAction.MOVED_MAP);
      parts.getMap().getState().getView().scrollBy(64, 64);
    });

    assertThat(isStepDone(parts.getTutorial())).isTrue();
  }

  private void startLessonAskingFor(PlayerAction action) {
    LessonStep step = new LessonStep("step", null, readings -> readings.hasDone(action), List.of());
    window
        .getParts()
        .getTutorial()
        .start(
            new Lesson("lesson", List.of(step)),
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

  private static boolean isStepDone(Tutorial tutorial) {
    return tutorial.getStep().orElseThrow().completed();
  }
}
