package micropolisj.presentation.compose.settings

import java.util.concurrent.CompletionStage
import java.util.function.Consumer
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Shows the settings dialog of [host] in the colors of the theme of [current] at the interface size
 * [zoom]: the [SettingsContent], closed by Save, Cancel and Escape. Save hands the edited options
 * to [onSave], which also applies a language that was chosen: the game shows it at once. [cityMode]
 * is the mode of the city shown now, which decides whether the effects of the modern mode can be
 * switched. Completes once the dialog is closed.
 */
@JvmOverloads
public fun showSettingsDialog(
  host: DialogHost,
  current: GameOptions,
  zoom: Float,
  cityMode: GameMode = GameMode.CLASSIC,
  onSave: Consumer<GameOptions>,
): CompletionStage<Unit> {
  return host.askThemed("settings.title", current.theme(), zoom, Unit) { answer ->
    SettingsContent(
      current,
      onSave = { onSave.accept(it) },
      onCancel = { answer(Unit) },
      cityMode = cityMode,
    )
  }
}
