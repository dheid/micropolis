package micropolisj.presentation.client.score;

import tools.jackson.databind.util.StdConverter;

/** Reads the name of a difficulty. */
final class ScoreLevelNumber extends StdConverter<ScoreLevel, Integer> {

  @Override
  public Integer convert(ScoreLevel level) {
    return level.getNumber();
  }
}
