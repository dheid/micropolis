package micropolisj.presentation.compose.dialog

/**
 * A button of a dialog: its [label] and what it does; a [destructive] one, which destroys something
 * that cannot be brought back, is drawn in the error color. A secondary one that is not [enabled]
 * cannot be pressed.
 */
public class DialogAction(
  public val label: String,
  public val destructive: Boolean,
  public val enabled: Boolean = true,
  public val onClick: () -> Unit,
) {
  /** A button that destroys nothing. */
  public constructor(label: String, onClick: () -> Unit) : this(label, false, true, onClick)
}
