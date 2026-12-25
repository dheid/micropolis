package micropolisj.presentation.client.score.listing;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;

/**
 * The choices among all boards that can have an online list, which needs no result of the player.
 * There is no choice of aids, as no result with aids goes into a list.
 */
public final class AllBoardChoices {

  private static final List<ScoreFilter> FILTERS =
      List.of(ScoreFilter.CATEGORY, ScoreFilter.MODE, ScoreFilter.DIFFICULTY);

  private AllBoardChoices() {}

  /**
   * Every board without aids: of each category and scenario, the given week, and the weeks of which
   * the local list has results.
   *
   * @param local the boards of the local list
   * @param week the board of the current week
   */
  public static List<ScoreBoard> everyBoard(List<ScoreBoard> local, ScoreBoard week) {
    Set<ScoreBoard> boards = new LinkedHashSet<>();
    for (ScoreCategory category : ScoreCategory.values()) {
      if (category == ScoreCategory.SCENARIO) {
        for (Scenario scenario : Scenario.values()) {
          boards.addAll(ofEveryKind(category, scenario.getKey()));
        }
      } else if (category != ScoreCategory.WEEKLY) {
        boards.addAll(ofEveryKind(category, ""));
      }
    }
    Stream.concat(local.stream(), Stream.of(week))
        .filter(board -> board.category() == ScoreCategory.WEEKLY)
        .map(AllBoardChoices::unaided)
        .forEach(boards::add);
    return List.copyOf(boards);
  }

  /** The choices of category, mode and difficulty, with the chosen board marked. */
  public static List<HighscoreChoice> choices(List<ScoreBoard> boards, ScoreBoard chosen) {
    return FILTERS.stream().map(filter -> HighscoreLabels.choice(boards, chosen, filter)).toList();
  }

  /** The board of an option of a choice, which keeps what it can of the other choices. */
  public static ScoreBoard choose(
      List<ScoreBoard> boards, ScoreBoard chosen, ScoreFilter filter, int option) {
    return BoardChoices.choose(boards, chosen, filter, option);
  }

  private static ScoreBoard unaided(ScoreBoard board) {
    return new ScoreBoard(
        board.category(), board.subject(), board.mode(), board.level(), /* aided= */ false);
  }

  private static List<ScoreBoard> ofEveryKind(ScoreCategory category, String subject) {
    List<ScoreBoard> boards = new ArrayList<>();
    for (GameMode mode : GameMode.values()) {
      for (int level = GameLevel.MIN_LEVEL; level <= GameLevel.MAX_LEVEL; level++) {
        boards.add(new ScoreBoard(category, subject, mode, level, /* aided= */ false));
      }
    }
    return boards;
  }
}
