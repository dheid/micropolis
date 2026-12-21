package micropolisj.gameplay.setting;

import java.util.EnumSet;
import java.util.Set;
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

  /**
   * The mode of new cities and of a city whose file stores none: the game starts cities in the
   * modern mode, and the player switches to the classic one (maintainer decision of 2026-12-21).
   */
  public static final GameMode DEFAULT = MODERN;

  @Getter private final int code;

  /**
   * The mode of a code of a city file, which is untrusted: only the classic code is the classic
   * mode, an unknown one is the {@link #DEFAULT}.
   */
  public static GameMode ofCode(int code) {
    return code == CLASSIC.code ? CLASSIC : DEFAULT;
  }

  /** The rules of the modern mode that a city starts with in this mode: all of them, or none. */
  public Set<CityRule> startingRules() {
    return this == MODERN ? EnumSet.allOf(CityRule.class) : EnumSet.noneOf(CityRule.class);
  }
}
