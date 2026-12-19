package micropolisj.presentation.compose.prompt

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.PromptKind
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.compose.Themed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText

// the width of a question, so that its message wraps into lines of a readable length
private val WIDTH = 440.dp

/**
 * Shows the prompt [spec] in a dialog of [host], as tall as its content, in the colors of [theme]
 * ([MicropolisTheme]) at the interface size [zoom], with [showDetailsLabel] on the button that
 * unfolds its details. Java cannot build composables, so this function hosts them. Completes with
 * the index of the chosen button, or the cancel button when the player closed the dialog.
 */
public fun askPrompt(
  host: DialogHost,
  spec: PromptSpec,
  showDetailsLabel: String,
  theme: InterfaceTheme,
  zoom: Float,
): CompletionStage<Int> {
  return host.ask(spec.title(), spec.cancelButton()) { answer ->
    Themed(theme, zoom) {
      // the footer spans the whole width, also under a short message
      Box(Modifier.width(WIDTH), propagateMinConstraints = true) {
        PromptContent(
          spec.message(),
          spec.details(),
          showDetailsLabel,
          guiText("prompt.details_expanded"),
          guiText("prompt.details_collapsed"),
          spec.buttons(),
          spec.defaultButton(),
          spec.cancelButton(),
          answer,
          iconOf(spec.kind()),
          spec.destructiveButton(),
        )
      }
    }
  }
}

private fun iconOf(kind: PromptKind): PromptIcon =
  when (kind) {
    PromptKind.INFORMATION -> PromptIcon.INFORMATION
    PromptKind.QUESTION -> PromptIcon.QUESTION
    PromptKind.WARNING -> PromptIcon.WARNING
    PromptKind.ERROR -> PromptIcon.ERROR
  }
