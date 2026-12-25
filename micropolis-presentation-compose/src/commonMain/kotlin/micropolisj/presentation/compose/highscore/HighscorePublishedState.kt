package micropolisj.presentation.compose.highscore

/**
 * How the marked result can be taken back from the Internet.
 *
 * @property remove the label of the button that removes it
 * @property copyKey the label of the button that copies its number and deletion key
 * @property keyUse what the key is for
 * @property copied what is said once the key is copied
 */
public class HighscorePublishedState(
  public val remove: String,
  public val copyKey: String,
  public val keyUse: String,
  public val copied: String,
)
