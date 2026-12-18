package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost

// the width of a question, so that its message wraps into lines of a readable length
private val WIDTH = 480.dp

/**
 * Shows the [PromptContent] in a dialog of [host], as tall as its content, in the colors of [theme]
 * ([MicropolisTheme]) at the interface size [zoom]. Java cannot build composables, so this function
 * hosts them. Completes with the index of the chosen button, or [cancelButton] when the player
 * closed the dialog.
 */
public fun askPrompt(
  host: DialogHost,
  title: String,
  message: String,
  details: String,
  showDetailsLabel: String,
  buttons: List<String>,
  defaultButton: Int,
  cancelButton: Int,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<Int> {
  return host.ask(title, cancelButton) { answer ->
    Themed(theme, zoom) {
      Box(Modifier.width(WIDTH)) {
        PromptContent(
          message,
          details,
          showDetailsLabel,
          guiText("prompt.details_expanded"),
          guiText("prompt.details_collapsed"),
          buttons,
          defaultButton,
          cancelButton,
          answer,
        )
      }
    }
  }
}
