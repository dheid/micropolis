package micropolisj.presentation.client.score.announcing;

import java.text.MessageFormat;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.listing.HighscoreLabels;
import micropolisj.presentation.client.text.GuiStrings;

/** The texts about results and the names of their boards. */
final class BoardTexts {

  private BoardTexts() {}

  /** The name of the board, which says so if it is one of runs with aids. */
  static String name(ScoreBoard board) {
    String category = HighscoreLabels.category(board);
    return board.aided() ? text("highscore.news.aided", category) : category;
  }

  static String ofBoard(ScoreBoard board, String sentence) {
    return text("highscore.news.board", name(board), sentence);
  }

  static String text(String key, Object... arguments) {
    String pattern = GuiStrings.STRINGS.getString(key);
    // only a text with placeholders is a pattern; in any other one an apostrophe stays
    return arguments.length == 0 ? pattern : MessageFormat.format(pattern, arguments);
  }
}
