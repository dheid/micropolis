package micropolisj.presentation.playtest.answer;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameLevel;

/** The game levels of the engine by name. */
@RequiredArgsConstructor
public enum Difficulty {
  EASY(GameLevel.MIN_LEVEL),
  MEDIUM(1),
  HARD(GameLevel.MAX_LEVEL);

  @Getter private final int level;

  static Difficulty forLevel(int level) {
    return Arrays.stream(values())
        .filter(difficulty -> difficulty.level == level)
        .findFirst()
        .orElseThrow();
  }
}
