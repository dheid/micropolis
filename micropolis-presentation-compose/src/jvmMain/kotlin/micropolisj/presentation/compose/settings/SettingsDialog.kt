package micropolisj.presentation.compose.settings

import androidx.compose.runtime.remember
import java.util.concurrent.CompletionStage
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.sharing.RemoveAllModel
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.SettingsChoice
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Shows the settings dialog of [host] in the colors of the theme of [current] at the interface size
 * [zoom]: the [SettingsContent], closed by Save, Cancel and Escape. Save hands the edited options,
 * and whether the hints are wanted again, to [onSave], which also applies a language that was
 * chosen: the game shows it at once. [cityMode] is the mode of the city shown now, which decides
 * whether the effects of the modern mode can be switched. [onPreview] hears each change before it
 * is saved, and gets [current] again if the dialog is closed without saving. [onEffectsSample] gets
 * the volume of the effects the player has just chosen, to play a sample of it. [removeAll] removes
 * all published results. Completes once the dialog is closed.
 */
@JvmOverloads
public fun showSettingsDialog(
  host: DialogHost,
  current: GameOptions,
  zoom: Float,
  cityMode: GameMode = GameMode.CLASSIC,
  onPreview: Consumer<GameOptions> = Consumer {},
  onEffectsSample: Consumer<Int> = Consumer {},
  removeAll: RemoveAllModel? = null,
  onSave: Consumer<SettingsChoice>,
): CompletionStage<Unit> {
  val saved = AtomicBoolean()
  val closed =
    host.askThemed("settings.title", current.theme(), zoom, Unit) { answer ->
      val hintsAgain = remember { AtomicBoolean() }
      SettingsContent(
        current,
        onSave = {
          saved.set(true)
          onSave.accept(SettingsChoice(it, hintsAgain.get()))
        },
        onCancel = { answer(Unit) },
        cityMode = cityMode,
        onShowHintsAgain = { hintsAgain.set(true) },
        onPreview = onPreview::accept,
        onEffectsSample = onEffectsSample::accept,
        removeAll = removeAll,
      )
    }
  // Cancel, Escape and the close button of the window give up what was only tried out
  return closed.whenComplete { _, _ ->
    if (!saved.get()) {
      onPreview.accept(current)
    }
  }
}
