package micropolisj.presentation.client.score;

import java.util.Arrays;
import tools.jackson.databind.util.StdConverter;

/** Writes a difficulty as its name. */
final class ScoreLevelName extends StdConverter<Integer, ScoreLevel> {

  @Override
  public ScoreLevel convert(Integer number) {
    return Arrays.stream(ScoreLevel.values())
        .filter(level -> level.getNumber() == number)
        .findFirst()
        .orElseThrow();
  }
}
