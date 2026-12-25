package micropolisj.presentation.compose.highscore

/**
 * How the marked result can be taken back from the Internet.
 *
 * @property menu the label of the button that opens the menu of what is rarely needed
 * @property remove the label of the entry that removes it
 * @property copyKey the label of the entry that copies its number and deletion key
 * @property copied what is said once the key is copied, with what the key is for
 */
public class HighscorePublishedState(
  public val menu: String,
  public val remove: String,
  public val copyKey: String,
  public val copied: String,
)
