package micropolisj.presentation.client.scenario;

import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.Speed;

/**
 * What the game does when a scenario is judged. A won scenario leaves the city to the player, who
 * may keep building; a lost one ends the game as {@code UILoseGame} of the original does: the city
 * stops and the player is asked what to play now.
 */
@RequiredArgsConstructor
public final class ScenarioVerdict {

  private final Consumer<Speed> speeds;
  private final Runnable chooseWhatToPlay;

  /** Reacts to a message of the city; all but a lost scenario are left to the message panes. */
  public void received(MicropolisMessage message) {
    if (message != MicropolisMessage.SCENARIO_LOST) {
      return;
    }
    speeds.accept(Speed.PAUSED);
    chooseWhatToPlay.run();
  }
}
