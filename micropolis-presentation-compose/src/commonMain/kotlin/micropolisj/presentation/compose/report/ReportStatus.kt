package micropolisj.presentation.compose.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * What becomes of a report: the [message], which screen readers read when it changes, a [link] to
 * read or copy (none if null) and what the player can do next.
 */
@Composable
public fun ReportStatus(
  message: String,
  primary: DialogAction,
  modifier: Modifier = Modifier,
  cancel: DialogAction? = null,
  secondary: List<DialogAction> = emptyList(),
  link: ReportLink? = null,
) {
  DialogButtons(
    primary = primary,
    cancel = cancel,
    secondary = secondary,
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(
      message,
      Modifier.semantics { liveRegion = LiveRegionMode.Polite },
      style = MicropolisTheme.type.body,
    )
    if (link != null) {
      Text(link.label, style = MicropolisTheme.type.label)
      SentPreview(link.address)
    }
  }
}
