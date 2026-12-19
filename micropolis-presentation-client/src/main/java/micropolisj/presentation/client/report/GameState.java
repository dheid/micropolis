package micropolisj.presentation.client.report;

import java.util.List;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.setting.GameOptions;

/**
 * The state of the game when a problem is reported.
 *
 * @param display the window and the screens
 * @param options the settings of the player
 * @param city the numbers and options of the city, without its name
 * @param messages the messages of the city, oldest first
 */
public record GameState(
    String display, GameOptions options, String city, List<MessageLine> messages) {

  public GameState {
    messages = List.copyOf(messages);
  }
}
