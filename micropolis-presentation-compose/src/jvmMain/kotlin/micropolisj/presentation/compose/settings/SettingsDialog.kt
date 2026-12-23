package micropolisj.presentation.compose.settings

import androidx.compose.runtime.remember
import java.util.concurrent.CompletionStage
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.SettingsChoice
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Shows the settings dialog of [host] in the colors of the theme of [current] at the interface size
 * [zoom]: the [SettingsContent], closed by Save, Cancel and Escape. Save hands the edited options,
 * and whether the hints are wanted again, to [onSave], which also applies a language that was
 * chosen: the game shows it at once. [cityMode] is the mode of the city shown now, which decides
 * whether the effects of the modern mode can be switched. Completes once the dialog is closed.
 */
@JvmOverloads
public fun showSettingsDialog(
  host: DialogHost,
  current: GameOptions,
  zoom: Float,
  cityMode: GameMode = GameMode.CLASSIC,
  onSave: Consumer<SettingsChoice>,
): CompletionStage<Unit> {
  return host.askThemed("settings.title", current.theme(), zoom, Unit) { answer ->
    val hintsAgain = remember { AtomicBoolean() }
    SettingsContent(
      current,
      onSave = { onSave.accept(SettingsChoice(it, hintsAgain.get())) },
      onCancel = { answer(Unit) },
      cityMode = cityMode,
      onShowHintsAgain = { hintsAgain.set(true) },
    )
  }
}
