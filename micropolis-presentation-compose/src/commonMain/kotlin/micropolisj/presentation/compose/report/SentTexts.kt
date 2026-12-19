package micropolisj.presentation.compose.report

/**
 * What the player is told after a report was sent: [message], then the [link] below [linkLabel].
 */
public class SentTexts(
  public val message: String,
  public val linkLabel: String,
  public val link: String,
  public val copyLink: String,
  public val copyPicture: String,
  public val close: String,
)
