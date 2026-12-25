package micropolisj.presentation.client.score;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.setting.GameLevel;

/** The names of the difficulties in the file, so that it needs no key to be read. */
@RequiredArgsConstructor
enum ScoreLevel {
  EASY(GameLevel.MIN_LEVEL),
  MEDIUM(GameLevel.MIN_LEVEL + 1),
  HARD(GameLevel.MAX_LEVEL);

  @Getter(AccessLevel.PACKAGE)
  private final int number;
}
