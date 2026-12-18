package micropolisj.presentation.client.keys;

import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.secret.SecretFinder;

/**
 * Everything the keys of the main window do, for a front end to feed with the key presses its
 * toolkit reports and its window did not use otherwise.
 */
@RequiredArgsConstructor
public final class GameKeys {
  private final ToolKeys tools;
  private final ContentKeys content;
  private final SecretFinder secrets;

  /** A key goes down; whether it was used. */
  public boolean pressed(Shortcut press) {
    return tools.pressed(press) || content.pressed(press);
  }

  /** A key comes up; whether it was used. */
  public boolean released(String key) {
    return tools.released(key);
  }

  /** The player typed a character. */
  public void typed(char character) {
    secrets.typed(character);
  }

  /** The window lost the focus, so that no key is held any more. */
  public void releaseAll() {
    tools.release();
  }
}
