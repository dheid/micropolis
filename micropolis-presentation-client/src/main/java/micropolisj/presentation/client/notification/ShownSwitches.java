package micropolisj.presentation.client.notification;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.bestcity.BestCityRow;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.scenario.ScenarioCardDisplay;
import micropolisj.presentation.client.setting.DisplaySwitch;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * Turns the parts on and off that the {@link DisplaySwitch switches} of the player name, the marks
 * of the vehicles on the small map, the card of the scenario in the classic mode and the comparison
 * with the best city.
 */
@RequiredArgsConstructor
public final class ShownSwitches {
  private final TileAnimation animation;
  private final MessageLog messages;
  private final NotificationBoard notices;
  private final MiniMapModel miniMap;
  private final ScenarioCardDisplay scenarioCard;
  private final BestCityRow bestCity;

  public void show(GameOptions options) {
    animation.setOn(options.isOn(DisplaySwitch.ANIMATION));
    messages.setWritten(options.isOn(DisplaySwitch.MESSAGES));
    notices.setOpening(options.isOn(DisplaySwitch.NOTICES));
    miniMap.showVehicles(options.miniMapVehicles());
    scenarioCard.showInClassic(options.announceScenario());
    bestCity.setOn(options.compareWithBestCity());
  }
}
