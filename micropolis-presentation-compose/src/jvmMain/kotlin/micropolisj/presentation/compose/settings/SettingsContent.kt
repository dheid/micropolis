package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.sharing.RemoveAllModel
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.SectionWidth
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the buttons and the margins of the dialog above and below the sections
private val AROUND_SECTIONS = 116.dp

/**
 * The settings form: the [SettingsSection]s in a list at the left, the rows of the chosen one at
 * the right. It shows and edits a copy of [options]; nothing leaves it until the player chooses
 * Save, which hands the edited options to [onSave] and then calls [onCancel] to close the dialog,
 * as Cancel and Escape do. The switch of an effect works while the mode it belongs to is that of
 * the city shown now, [cityMode], or that of new cities. Reset only shows the defaults. Save calls
 * [onShowHintsAgain] before [onSave] if the player asked for it. The save button has the focus, so
 * that Enter saves. [onPreview] gets the options after each change, so that the music can be heard
 * as it will be; whoever shows the form restores it if nothing is saved. [onEffectsSample] gets the
 * volume of the sound effects when the player lets go of its slider, so that it can be heard.
 * [removeAll] removes all published results, in a game that can publish them.
 */
@Composable
public fun SettingsContent(
  options: GameOptions,
  onSave: (GameOptions) -> Unit,
  onCancel: () -> Unit,
  cityMode: GameMode = GameMode.CLASSIC,
  onShowHintsAgain: () -> Unit = {},
  onPreview: (GameOptions) -> Unit = {},
  onEffectsSample: (Int) -> Unit = {},
  removeAll: RemoveAllModel? = null,
) {
  val model = remember { SettingsModel(options) }
  var shown by remember { mutableStateOf(options) }
  var section by remember { mutableStateOf(SettingsSection.GAME) }
  val effectQuery = remember { EffectQuery() }
  val hintsAgain = remember { HintsAgain() }
  val change = { edit: SettingsModel.() -> Unit ->
    model.edit()
    shown = model.options
    onPreview(shown)
  }
  // read from the model, which is up to date even before the form is drawn again
  val sample = { onEffectsSample(model.options.effectsVolume()) }
  // the labels are read outside the lambdas, so that these capture them: the Compose compiler
  // would otherwise keep a lambda without captures in a static field (ArchitectureTest)
  val reset = guiText("settings.reset")
  val cancel = guiText("settings.cancel")
  val save = guiText("settings.save")
  val sectionsLabel = guiText("settings.sections")
  val sectionNames = SettingsSection.entries.map { guiText(it.key) }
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
              if (hintsAgain.wanted) {
                onShowHintsAgain()
              }
              onSave(shown)
              onCancel()
            },
          cancel = DialogAction(cancel, onCancel),
          onEscape = escape,
          secondary = listOf(DialogAction(reset) { change { reset() } }),
        ) {
          Row {
            SectionList(sectionsLabel, sectionNames, section.ordinal) {
              section = SettingsSection.entries[it]
            }
            SectionPages(
              section,
              room =
                if (screenHeight.isSpecified) (screenHeight - AROUND_SECTIONS).coerceAtLeast(0.dp)
                else Dp.Infinity,
              Modifier.width(sectionWidth).startDivider(),
            ) { page ->
              Column(
                Modifier.fillMaxWidth().padding(start = MicropolisTheme.spacing.l),
                verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
              ) {
                Text(
                  guiText(page.key),
                  Modifier.padding(bottom = MicropolisTheme.spacing.xs),
                  style = MicropolisTheme.type.heading,
                )
                page.Rows(
                  shown,
                  model.isSmoothScaling,
                  modes = setOf(cityMode, shown.newCityMode()),
                  effectQuery,
                  hintsAgain,
                  change,
                  sample,
                  removeAll,
                )
              }
            }
          }
        }
      }
    }
  }
}
