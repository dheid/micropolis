package micropolisj.presentation.compose.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ICON_SIZE = 64.dp

/**
 * The content of the About dialog: the icon, name and version of the game with a button that copies
 * the [report], above the tabs with information and links, credits and licenses. [onOpen] opens an
 * address in the browser and tells whether one started; [onCopy] puts the report on the clipboard;
 * [onClose] closes the dialog, also on Escape.
 */
@Composable
public fun AboutContent(
  texts: AboutTexts,
  report: String,
  onOpen: (String) -> Boolean,
  onCopy: (String) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageBitmap? = null,
) {
  DialogButtons(
    primary = DialogAction(texts.close, onClose),
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    AboutHeader(texts, report, icon, onCopy)
    AboutTabs(texts, onOpen)
  }
}

@Composable
private fun AboutHeader(
  texts: AboutTexts,
  report: String,
  icon: ImageBitmap?,
  onCopy: (String) -> Unit,
) {
  var copied by remember { mutableStateOf(false) }
  Row(
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      // the icon is pixel art, so it is scaled without smoothing
      Image(
        icon,
        contentDescription = null,
        modifier = Modifier.size(ICON_SIZE),
        filterQuality = FilterQuality.None,
      )
    }
    Column(Modifier.weight(1f)) {
      Text(texts.title, style = MicropolisTheme.type.heading, fontWeight = FontWeight.Bold)
      Text(texts.version, style = MicropolisTheme.type.caption)
    }
    Column(horizontalAlignment = Alignment.End) {
      OutlinedButton(
        onClick =
          clicking {
            onCopy(report)
            copied = true
          },
        modifier = Modifier.buttonFocusRing(),
        shape = MicropolisTheme.shapes.button,
      ) {
        Text(texts.copy)
      }
      if (copied) Text(texts.copied, style = MicropolisTheme.type.caption)
    }
  }
}
