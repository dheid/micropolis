package micropolisj.presentation.client.tutorial;

import java.util.concurrent.CompletionStage;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/**
 * What the tools cause, passed on to the window; the tutorial looks at the city again after every
 * change, undo and redo included, and hears of the questions about zones; a question about other
 * land does not count.
 */
@RequiredArgsConstructor
final class TutorialToolFeedback implements ToolFeedback {
  private final ToolFeedback effects;
  private final Tutorial tutorial;

  @Override
  public void queried(int x, int y) {
    effects.queried(x, y);
    if (tutorial.getTiles().filter(tiles -> ZonePlaces.isPartOfAZone(tiles, x, y)).isPresent()) {
      tutorial.playerDid(PlayerAction.ASKED_ABOUT_ZONE);
    }
  }

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return effects.confirmDemolition(warning);
  }

  @Override
  public void built() {
    effects.built();
    tutorial.cityChanged();
  }

  @Override
  public void message(MicropolisMessage message) {
    effects.message(message);
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    effects.sound(sound, location);
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    effects.builtWith(tool, location);
  }

  @Override
  public void strokeGrew(CityLocation at) {
    effects.strokeGrew(at);
  }

  @Override
  public void applied(MicropolisTool tool, CityRect area) {
    effects.applied(tool, area);
  }

  @Override
  public void playerActed() {
    effects.playerActed();
  }
}
