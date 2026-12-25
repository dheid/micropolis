package micropolisj.presentation.compose.publish

/**
 * One line of what leaves the computer.
 *
 * @property label what it is
 * @property value what it is in words
 * @property control what below the line changes it
 */
public class PublishRow(
  public val label: String,
  public val value: String,
  public val control: PublishControl = PublishControl.NONE,
)
