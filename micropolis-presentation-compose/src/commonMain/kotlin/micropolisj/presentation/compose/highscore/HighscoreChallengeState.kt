package micropolisj.presentation.compose.highscore

/**
 * A result passed on as a challenge.
 *
 * @property button the label of the button that copies it
 * @property text what is copied
 * @property copied the line that confirms it
 */
public class HighscoreChallengeState(
  public val button: String,
  public val text: String,
  public val copied: String,
)
