package micropolisj.presentation.client.score.weekly;

import java.time.LocalDate;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;

/** The board of a week, known from the date alone, without making its map. */
public final class WeekBoards {

  private WeekBoards() {}

  /** The board of the results without aids of the week of the day. */
  public static ScoreBoard ofDay(LocalDate day) {
    return new ScoreBoard(
        ScoreCategory.WEEKLY,
        WeekSeeds.nameOf(day),
        GameMode.MODERN,
        WeekSeeds.levelOf(day),
        /* aided= */ false);
  }
}
