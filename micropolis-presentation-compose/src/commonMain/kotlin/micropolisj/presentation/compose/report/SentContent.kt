package micropolisj.presentation.compose.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * What the player is told after sending a report, with the link to the form to read or copy it;
 * [onCopyPicture] puts the picture on the clipboard again (none if null).
 */
@Composable
public fun SentContent(
  texts: SentTexts,
  onCopyLink: () -> Unit,
  onCopyPicture: (() -> Unit)?,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  DialogButtons(
    primary = DialogAction(texts.close, onClose),
    secondary =
      listOfNotNull(
        DialogAction(texts.copyLink, onCopyLink),
        onCopyPicture?.let { DialogAction(texts.copyPicture, it) },
      ),
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(texts.message, style = MicropolisTheme.type.body)
    Text(texts.linkLabel, style = MicropolisTheme.type.label)
    SentPreview(texts.link)
  }
}
