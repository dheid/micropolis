package micropolisj.gameplay.setting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Whether a city is played as the original game or in the modern mode. The city file stores the
 * code.
 */
@RequiredArgsConstructor
public enum GameMode {
  CLASSIC(0),
  MODERN(1);

  @Getter private final int code;

  /** The mode of a code of a city file, which is untrusted: an unknown one is the classic mode. */
  public static GameMode ofCode(int code) {
    return code == MODERN.code ? MODERN : CLASSIC;
  }
}
