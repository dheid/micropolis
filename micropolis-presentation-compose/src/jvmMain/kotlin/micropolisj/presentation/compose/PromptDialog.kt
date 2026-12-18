package micropolisj.presentation.compose

import java.awt.Component
import java.awt.Dimension
import micropolisj.foundation.setting.InterfaceTheme

/**
 * Shows the [PromptContent] in a modal dialog of the size [size] on top of [parent], in the colors
 * of [theme] ([MicropolisTheme]) at the interface size [zoom], and waits until the player has
 * answered or closed it. Java cannot build the composable lambda that `setContent` takes, so this
 * function hosts it for the Swing windows. Returns the index of the chosen button, or
 * [cancelButton] when the player closed the dialog.
 */
public fun askPrompt(
  parent: Component,
  title: String,
  message: String,
  details: String,
  showDetailsLabel: String,
  buttons: List<String>,
  defaultButton: Int,
  cancelButton: Int,
  theme: InterfaceTheme,
  zoom: Float,
  size: Dimension,
): Int {
  var answer = cancelButton
  modalDialog(windowOf(parent), title, size) { dialog ->
      InterfaceScale(zoom) {
        MicropolisTheme(theme) {
          PromptContent(message, details, showDetailsLabel, buttons, defaultButton, cancelButton) {
            answer = it
            dialog.dispose()
          }
        }
      }
    }
    .isVisible = true
  return answer
}
