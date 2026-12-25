package micropolisj.presentation.client.notification;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.bestcity.BestCityRow;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.scenario.ScenarioCardDisplay;
import micropolisj.presentation.client.setting.DisplaySwitch;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class ShownSwitchesTest {
  private final MessageLog messages = new MessageLog();
  private final NotificationBoard notices =
      new NotificationBoard(
          new City(new Random(1)).getMapSource(), rule -> false, () -> GameMode.CLASSIC);
  private final MiniMapModel miniMap =
      new MiniMapModel(new City(new Random(1)).getMapSource(), new StillViewport());
  private final ScenarioCardDisplay scenarioCard = new ScenarioCardDisplay();
  private final BestCityRow bestCity = new BestCityRow();
  private final ShownSwitches switches =
      new ShownSwitches(new TileAnimation(), messages, notices, miniMap, scenarioCard, bestCity);

  private void switchOff(DisplaySwitch part) {
    switches.show(GameOptions.defaults().withSwitchedOff(Set.of(part)));
    messages.appendCityMessage(MicropolisMessage.HIGH_CRIME, null);
    notices.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0);
  }

  @Test
  void showsTheVehiclesOfTheSmallMapWhenAsked() {
    switches.show(GameOptions.defaults().withMiniMapVehicles(true));

    assertThat(miniMap.isShowingVehicles()).isTrue();
  }

  @Test
  void hidesTheComparisonWithTheBestCityWhenSwitchedOff() {
    switches.show(GameOptions.defaults().withCompareWithBestCity(false));

    assertThat(bestCity.isOn()).isFalse();
  }

  @Test
  void showsTheCardOfTheScenarioInTheClassicModeWhenTheGoalIsAskedFor() {
    switches.show(GameOptions.defaults().withAnnounceScenario(true));

    assertThat(scenarioCard.isShownInClassic()).isTrue();
  }

  @Test
  void keepsTheNoticesWhenOnlyMessagesAreOff() {
    switchOff(DisplaySwitch.MESSAGES);

    assertThat(notices.isShown()).isTrue();
  }

  @Test
  void keepsTheTextWhenOnlyNoticesAreOff() {
    switchOff(DisplaySwitch.NOTICES);

    assertThat(messages.lines()).hasSize(1);
  }
}
