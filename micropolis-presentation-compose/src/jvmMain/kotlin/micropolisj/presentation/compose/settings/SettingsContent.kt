package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room for the rows of a section; with the list of sections and the margins the dialog fits a
// screen of 1280 pixels at twice the interface size
private val SECTION_WIDTH = 380.dp

// the height of the tallest section in English, so that the dialog keeps its size when the player
// moves between the sections; a longer language may make a section taller
private val SECTION_MIN_HEIGHT = 256.dp

/**
 * The settings form: the [SettingsSection]s in a list at the left, the rows of the chosen one at
 * the right. It shows and edits a copy of [options]; nothing leaves it until the player chooses
 * Save, which hands the edited options to [onSave] and then calls [onCancel] to close the dialog,
 * as Cancel and Escape do. The switches of the effects of the modern mode work while the mode of
 * the city shown now, [cityMode], or the mode of new cities is the modern one. Reset only shows the
 * defaults. The save button has the focus, so that Enter saves.
 */
@Composable
public fun SettingsContent(
  options: GameOptions,
  onSave: (GameOptions) -> Unit,
  onCancel: () -> Unit,
  cityMode: GameMode = GameMode.CLASSIC,
) {
  val model = remember { SettingsModel(options) }
  var shown by remember { mutableStateOf(options) }
  var section by remember { mutableStateOf(SettingsSection.GAME) }
  val change = { edit: SettingsModel.() -> Unit ->
    model.edit()
    shown = model.options
  }
  // the labels are read outside the lambdas, so that these capture them: the Compose compiler
  // would otherwise keep a lambda without captures in a static field (ArchitectureTest)
  val reset = guiText("settings.reset")
  val cancel = guiText("settings.cancel")
  val save = guiText("settings.save")
  BoxWithConstraints {
    val screenHeight = if (constraints.hasBoundedHeight) maxHeight else Dp.Unspecified
    CompositionLocalProvider(LocalDialogHeight provides screenHeight) {
      CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        DialogButtons(
          primary =
            DialogAction(save) {
              onSave(shown)
              onCancel()
            },
          cancel = DialogAction(cancel, onCancel),
          secondary = listOf(DialogAction(reset) { change { reset() } }),
        ) {
          val divider = MaterialTheme.colorScheme.outlineVariant
          val line = MicropolisTheme.sizes.divider
          Row {
            SectionList(section) { section = it }
            Column(
              Modifier.width(SECTION_WIDTH)
                .drawBehind {
                  drawLine(divider, Offset.Zero, Offset(0f, size.height), line.toPx())
                }
                .heightIn(min = SECTION_MIN_HEIGHT)
                .padding(start = MicropolisTheme.spacing.l),
              verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
            ) {
              Text(
                guiText(section.key),
                Modifier.padding(bottom = MicropolisTheme.spacing.xs),
                style = MicropolisTheme.type.heading,
              )
              section.Rows(
                shown,
                model.isSmoothScaling,
                effectsOn = cityMode == GameMode.MODERN || shown.newCityMode() == GameMode.MODERN,
                change,
              )
            }
          }
        }
      }
    }
  }
}
