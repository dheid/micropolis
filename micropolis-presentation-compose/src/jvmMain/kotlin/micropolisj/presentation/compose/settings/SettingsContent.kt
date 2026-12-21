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
import micropolisj.presentation.client.settingspanel.SectionWidth
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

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
  val effectQuery = remember { EffectQuery() }
  val change = { edit: SettingsModel.() -> Unit ->
    model.edit()
    shown = model.options
  }
  // the labels are read outside the lambdas, so that these capture them: the Compose compiler
  // would otherwise keep a lambda without captures in a static field (ArchitectureTest)
  val reset = guiText("settings.reset")
  val cancel = guiText("settings.cancel")
  val save = guiText("settings.save")
  // Escape first clears the filter of the effects, then it closes the dialog
  val escape = {
    if (effectQuery.isNotEmpty()) {
      effectQuery.text = ""
    } else {
      onCancel()
    }
  }
  BoxWithConstraints {
    val screenHeight = if (constraints.hasBoundedHeight) maxHeight else Dp.Unspecified
    // the room for the rows of a section: wide where the screen has room, so that no name wraps
    val sectionWidth =
      if (constraints.hasBoundedWidth) SectionWidth.forAvailableWidth(maxWidth.value.toInt()).dp
      else SectionWidth.MINIMUM.dp
    CompositionLocalProvider(LocalDialogHeight provides screenHeight) {
      CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        DialogButtons(
          primary =
            DialogAction(save) {
              onSave(shown)
              onCancel()
            },
          cancel = DialogAction(cancel, onCancel),
          onEscape = escape,
          secondary = listOf(DialogAction(reset) { change { reset() } }),
        ) {
          val divider = MaterialTheme.colorScheme.outlineVariant
          val line = MicropolisTheme.sizes.divider
          Row {
            SectionList(section) { section = it }
            Column(
              Modifier.width(sectionWidth)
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
                effectQuery,
                change,
              )
            }
          }
        }
      }
    }
  }
}
