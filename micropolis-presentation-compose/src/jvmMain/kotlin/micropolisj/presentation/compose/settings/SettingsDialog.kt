package micropolisj.presentation.compose.settings

import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Shows the settings dialog of [host] in the colors of the theme of [current] at the interface size
 * [zoom]: the [SettingsContent], closed by Save, Cancel and Escape. Save hands the edited options
 * to [onSave]. The language is applied on the next start, because the resource bundles are loaded
 * when the main window class is initialized. Completes once the dialog is closed.
 */
public fun showSettingsDialog(
  host: DialogHost,
  current: GameOptions,
  zoom: Float,
  onSave: Consumer<GameOptions>,
): CompletionStage<Unit> {
  return host.askThemed("settings.title", current.theme(), zoom, Unit) { answer ->
    SettingsContent(current, onSave = { onSave.accept(it) }, onCancel = { answer(Unit) })
  }
}
