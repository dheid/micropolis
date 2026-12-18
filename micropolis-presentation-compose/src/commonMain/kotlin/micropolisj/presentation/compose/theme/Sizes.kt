package micropolisj.presentation.compose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The sizes of controls that every part of the interface shares. */
@Immutable
public class Sizes(
  /** The smallest pointer target (WCAG 2.5.8): dividers, fold bars. */
  public val target: Dp,
  /** The height of compact controls: the buttons of the status bar, segmented rows. */
  public val control: Dp,
  /** A small icon beside text. */
  public val smallIcon: Dp,
  /** An icon of its own. */
  public val icon: Dp,
  /** The line of a divider, drawn inside a [target]. */
  public val divider: Dp,
  /** The width of the ring around the control that has the focus. */
  public val focusRing: Dp,
)

/** The sizes of [MicropolisTheme.sizes]. */
public val DEFAULT_SIZES: Sizes =
  Sizes(
    target = 24.dp,
    control = 32.dp,
    smallIcon = 16.dp,
    icon = 24.dp,
    divider = 1.dp,
    focusRing = 2.dp,
  )
