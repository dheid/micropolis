package micropolisj.presentation.compose.highscore

/**
 * The rules of the highscores: the [link] that unfolds them, the words a screen reader says for its
 * [expanded] and [collapsed] state, and the [sentences] of the rules, one on each line.
 */
public class HighscoreRulesState(
  public val link: String,
  public val expanded: String,
  public val collapsed: String,
  public val sentences: List<String>,
)
