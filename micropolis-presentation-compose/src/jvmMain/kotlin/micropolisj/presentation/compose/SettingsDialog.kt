package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel
import java.awt.Dialog
import java.awt.Dimension
import java.awt.Window
import java.util.Locale
import java.util.function.Consumer
import javax.swing.JDialog
import micropolisj.presentation.client.setting.GameOptions

// the height of the form in French at the largest interface size, which has the most lines
private const val DIALOG_HEIGHT = 440

/**
 * The modal settings dialog of [owner] in the colors of the theme of [current] at the interface
 * size [zoom]: the [SettingsContent], closed by Save, Cancel and Escape. Save hands the edited
 * options to [onSave]. The language is applied on the next start, because the resource bundles are
 * loaded when the main window class is initialized.
 */
public fun settingsDialog(
  owner: Window,
  current: GameOptions,
  zoom: Float,
  onSave: Consumer<GameOptions>,
): Dialog {
  val dialog = JDialog(owner)
  dialog.title = formatGuiText(Locale.getDefault(), "settings.title", emptyArray())
  dialog.isModal = true
  dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
  val panel = ComposePanel()
  panel.setContent {
    InterfaceScale(zoom) {
      MicropolisTheme(current.theme()) {
        SettingsContent(current, onSave = { onSave.accept(it) }, onCancel = { dialog.dispose() })
      }
    }
  }
  forwardShortcuts(panel)
  panel.preferredSize =
    Dimension((SETTINGS_WIDTH.value * zoom).toInt(), (DIALOG_HEIGHT * zoom).toInt())
  dialog.contentPane.add(panel)
  dialog.pack()
  dialog.setLocationRelativeTo(owner)
  return dialog
}
