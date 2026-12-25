package micropolisj.presentation.compose.highscore

/**
 * One choice above the list.
 *
 * @property label the name of the choice
 * @property options the names of what can be chosen
 * @property chosen the index of the chosen option
 * @property more what else the menu of the choice offers, below its options, `null` for nothing
 */
public class HighscoreChoiceState(
  public val label: String,
  public val options: List<String>,
  public val chosen: Int,
  public val more: String? = null,
)
