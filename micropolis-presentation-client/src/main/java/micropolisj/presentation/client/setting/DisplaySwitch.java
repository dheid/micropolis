package micropolisj.presentation.client.setting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The switches of the Options menu of the original game, all on at first. The key names the menu
 * item and the stored preference.
 */
@Getter
@RequiredArgsConstructor
public enum DisplaySwitch {
  /** The tiles that loop, such as smoke, radar, fire and cars, move. */
  ANIMATION("animation"),
  /** The messages of the city and of the tools are written to the message list. */
  MESSAGES("messages"),
  /** Important events open a notice with a picture of the place. */
  NOTICES("notices");

  private final String key;
}
