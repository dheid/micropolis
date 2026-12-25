package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.DEFAULT_SIZES
import micropolisj.presentation.compose.theme.DEFAULT_SPACING

/** How much room the shared parts of a dialog take: its margin, its footer and its buttons. */
@Immutable
internal class DialogDensity(
  /** Between the edge of the window and the content. */
  val margin: Dp,
  /** Above and below the buttons of the footer. */
  val footerPadding: Dp,
  /** The least height of a button. */
  val buttonHeight: Dp,
  /** Around the label of a button. */
  val buttonPadding: PaddingValues,
  /** The least height of a link, such as the one of a folded part. */
  val linkHeight: Dp,
  /** Around the label of a link. */
  val linkPadding: PaddingValues,
  /** How far a link reaches into the margin, so that its label stands at the margin. */
  val linkOutset: Dp,
  /** The width of a question, so that its message wraps into lines of a readable length. */
  val questionWidth: Dp,
)

private val LINK_OUTSET = 4.dp

private val ROOMY =
  DialogDensity(
    margin = DEFAULT_SPACING.l,
    // the footer of the mockups is 14 dp high above and below its buttons
    footerPadding = 14.dp,
    buttonHeight = ButtonDefaults.MinHeight,
    buttonPadding = ButtonDefaults.ContentPadding,
    linkHeight = ButtonDefaults.MinHeight,
    linkPadding = ButtonDefaults.TextButtonContentPadding,
    linkOutset = 0.dp,
    questionWidth = 440.dp,
  )

private val COMPACT =
  DialogDensity(
    margin = DEFAULT_SPACING.m,
    footerPadding = 10.dp,
    buttonHeight = DEFAULT_SIZES.control,
    buttonPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
    linkHeight = DEFAULT_SIZES.target,
    linkPadding = PaddingValues(horizontal = LINK_OUTSET, vertical = 2.dp),
    linkOutset = LINK_OUTSET,
    questionWidth = 400.dp,
  )

/** The density of the dialog around, that of most dialogs unless [CompactDialog] sets another. */
internal val LocalDialogDensity: ProvidableCompositionLocal<DialogDensity> =
  staticCompositionLocalOf {
    ROOMY
  }

/**
 * Draws the dialog in [content] with narrow margins and low controls: for a dialog that shows much
 * at once, or that opens over such a one. The text keeps its size.
 */
@Composable
internal fun CompactDialog(content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalDialogDensity provides COMPACT,
    // Material keeps 48 dp free for a finger around each control otherwise
    LocalMinimumInteractiveComponentSize provides DEFAULT_SIZES.target,
    content = content,
  )
}
