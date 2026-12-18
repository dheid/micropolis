package micropolisj.presentation.compose

import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.DialogSize

/**
 * Shows the [PromptContent] in a dialog of [host] of the size [size], in the colors of [theme]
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
  size: DialogSize,
): CompletionStage<Int> =
  host.ask(title, size, cancelButton) { answer ->
    Themed(theme, zoom) {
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
