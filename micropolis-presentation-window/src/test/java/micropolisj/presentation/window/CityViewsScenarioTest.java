package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.compose.sidepanel.SidePanel;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** The card of the scenario that the side panel of a window shows of its city. */
@NullMarked
class CityViewsScenarioTest {
  private final City city = new City(new Random(1));
  private final SidePanel panel =
      SidePanels.create(
          MiniMaps.forMap(city.getMapSource(), CityViewsFixture.viewsOf(city).map()),
          new NotificationBoard(city.getMapSource(), rule -> false, () -> GameMode.CLASSIC));

  @Test
  void showsTheCardOfTheScenarioTheCityPlays() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getEvaluation().getScenario().setProgress(Scenario.DETROIT.start());

    assertThat(CityViews.scenarioCard(panel, city).row()).isPresent();
  }

  @Test
  void showsItInTheClassicModeWhenThePanelIsToldTo() {
    city.getSettings().setMode(GameMode.CLASSIC);
    city.getEvaluation().getScenario().setProgress(Scenario.DETROIT.start());
    panel.getScenarioCard().showInClassic(true);

    assertThat(CityViews.scenarioCard(panel, city).row()).isPresent();
  }
}
