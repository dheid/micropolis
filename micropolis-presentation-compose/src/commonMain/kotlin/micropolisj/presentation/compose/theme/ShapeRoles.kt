package micropolisj.presentation.compose.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** The outlines of the interface. */
@Immutable
public class ShapeRoles(
  /** Buttons, segmented controls and chips. */
  public val control: Shape,
  /** Panels and bars, flat like the original. */
  public val surface: Shape,
)

/** The outlines of [MicropolisTheme.shapes]. */
public val DEFAULT_SHAPES: ShapeRoles =
  ShapeRoles(control = RoundedCornerShape(4.dp), surface = RectangleShape)
