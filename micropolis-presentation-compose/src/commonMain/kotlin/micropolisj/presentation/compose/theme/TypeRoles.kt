package micropolisj.presentation.compose.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

// the OpenType feature of figures with equal widths, so that numbers line up in columns
private const val TABULAR_FIGURES = "tnum"

/**
 * The text styles of the interface by their role, taken from the theme's [typography], so that
 * nothing is smaller than the theme's smallest text.
 */
@Immutable
public class TypeRoles(typography: Typography, variantColor: Color) {
  /** The title of a dialog. */
  public val heading: TextStyle = typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)

  /** The header of a section or a group. */
  public val section: TextStyle = typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)

  /** Running text. */
  public val body: TextStyle = typography.bodyLarge

  /** Numbers in bars and tables. */
  public val value: TextStyle = typography.bodyLarge.copy(fontFeatureSettings = TABULAR_FIGURES)

  /** The label of a control: check boxes, radio buttons, menu buttons. */
  public val label: TextStyle = typography.labelLarge

  /** Hints and empty states. */
  public val caption: TextStyle = typography.bodyMedium.copy(color = variantColor)
}
