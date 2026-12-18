package micropolisj.presentation.compose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The distances of the interface, on a grid of 4 dp, so that every dialog and panel keeps the same
 * rhythm (docs/UI_GUIDELINES.md, Dialog layout and visual hierarchy).
 */
@Immutable
public class Spacing(
  /** Between a label and its value, or an icon and its text. */
  public val xs: Dp,
  /** Between related controls: the buttons of a row, the rows of a table. */
  public val s: Dp,
  /** The margin of a dialog, and between groups. */
  public val m: Dp,
  /** Between sections. */
  public val l: Dp,
  /** What sets a control apart from its row, as the cancel slot of a dialog's buttons. */
  public val apart: Dp,
)

/** The distances of [MicropolisTheme.spacing]. */
public val DEFAULT_SPACING: Spacing =
  Spacing(xs = 4.dp, s = 8.dp, m = 16.dp, l = 24.dp, apart = 32.dp)
