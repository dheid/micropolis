package micropolisj.playtest;

import java.util.Arrays;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.setting.GameLevel;

/** The game levels of the engine by name. */
@RequiredArgsConstructor
enum Difficulty {
  EASY(GameLevel.MIN_LEVEL),
  MEDIUM(1),
  HARD(GameLevel.MAX_LEVEL);

  @Getter(AccessLevel.PACKAGE)
  private final int level;

  static Difficulty forLevel(int level) {
    return Arrays.stream(values())
        .filter(difficulty -> difficulty.level == level)
        .findFirst()
        .orElseThrow();
  }
}
