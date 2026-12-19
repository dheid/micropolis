package micropolisj.presentation.compose.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** The outlines of the interface. */
@Immutable
public class ShapeRoles(
  /** Segmented controls, chips and the buttons of the status bar. */
  public val control: Shape,
  /**
   * The buttons of dialogs and panels, slightly rounded as in the mockups instead of round ends.
   */
  public val button: Shape,
  /**
   * The focus ring around a filled button that `insideFocusRing` sets in: rounder than [button] by
   * the ring and its gap, so that it runs parallel to the corners.
   */
  public val buttonRing: Shape,
  /** Panels and bars, flat like the original. */
  public val surface: Shape,
)

/** The outlines of [MicropolisTheme.shapes]. */
public val DEFAULT_SHAPES: ShapeRoles =
  ShapeRoles(
    control = RoundedCornerShape(4.dp),
    button = RoundedCornerShape(8.dp),
    buttonRing = RoundedCornerShape(12.dp),
    surface = RectangleShape,
  )
