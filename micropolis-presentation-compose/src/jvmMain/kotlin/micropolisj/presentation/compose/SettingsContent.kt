package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.SettingsChoices
import micropolisj.presentation.client.settingspanel.SettingsModel

/** The width of the settings form before the interface size is applied. */
internal val SETTINGS_WIDTH: Dp = 720.dp

private val PADDING = 12.dp
private val RELATED = 4.dp
private val ROW_HEIGHT = 28.dp

/**
 * The settings form. It shows and edits a copy of [options]; nothing leaves it until the player
 * chooses Save, which hands the edited options to [onSave] and then calls [onCancel] to close the
 * dialog, as Cancel and Escape do. Reset only shows the defaults. The save button has the focus, so
 * that Enter saves.
 */
@Composable
public fun SettingsContent(
  options: GameOptions,
  onSave: (GameOptions) -> Unit,
  onCancel: () -> Unit,
) {
  val model = remember { SettingsModel(options) }
  var shown by remember { mutableStateOf(options) }
  val change = { edit: SettingsModel.() -> Unit ->
    model.edit()
    shown = model.options
  }
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { focus.requestFocus() }
  CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
    Column(
      Modifier.width(SETTINGS_WIDTH).padding(PADDING).onPreviewKeyEvent { event ->
        val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (isEscape) onCancel()
        isEscape
      },
      verticalArrangement = Arrangement.spacedBy(RELATED),
    ) {
      Switches(shown, model.isSmoothScaling, change)
      Choices(shown, change)
      Buttons(
        onReset = { change { reset() } },
        onCancel = onCancel,
        onSave = {
          onSave(shown)
          onCancel()
        },
        focus = focus,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Switches(
  options: GameOptions,
  smooth: Boolean,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(PADDING)) {
    Switch("settings.autosave", options.autosave()) { change { setAutosave(it) } }
    Switch("settings.smooth_scaling", smooth) {
      change { setSmoothScaling(it) }
    }
    Switch("settings.pause_in_background", options.pauseInBackground()) {
      change { setPauseInBackground(it) }
    }
    Switch("settings.explanations", options.explanations()) { change { setExplanations(it) } }
    Switch("settings.sound", options.sound()) { change { setSound(it) } }
    Switch("settings.reduce_motion", options.reducedMotion()) { change { setReducedMotion(it) } }
    Switch("settings.undo", options.undo()) { change { setUndo(it) } }
    Switch("settings.resume_last_city", options.resumeLastCity()) {
      change { setResumeLastCity(it) }
    }
    Switch("settings.praise", options.praise()) { change { setPraise(it) } }
  }
}

@Composable
private fun Choices(options: GameOptions, change: (SettingsModel.() -> Unit) -> Unit) {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  LabeledRow("settings.difficulty") {
    SettingsChoices.DIFFICULTIES.forEach { level ->
      Radio(SettingsChoices.difficultyName(level), options.difficulty() == level) {
        change { setDifficulty(level) }
      }
    }
  }
  Dropdown("settings.theme", options.theme(), SettingsChoices.THEMES, SettingsChoices::themeName) {
    change { setTheme(it) }
  }
  Dropdown(
    "settings.wheel",
    options.wheel(),
    SettingsChoices.WHEEL_MODES,
    SettingsChoices::wheelName,
  ) {
    change { setWheel(it) }
  }
  Dropdown(
    "settings.language",
    options.language(),
    SettingsChoices.LANGUAGES,
    SettingsChoices::languageName,
  ) {
    change { setLanguage(it) }
  }
  Dropdown("settings.zoom", options.zoom(), SettingsChoices.ZOOM_LEVELS, Int::toString) {
    change { setZoom(it) }
  }
  Dropdown(
    "settings.ui_scale",
    options.uiScale(),
    SettingsChoices.UI_SCALES,
    { SettingsChoices.uiScaleName(it, locale) },
    enabled = SettingsChoices.UI_SCALES.size > 1,
  ) {
    change { setUiScale(it) }
  }
}

@Composable
private fun Switch(key: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.defaultMinSize(minHeight = ROW_HEIGHT)
      .toggleable(checked, role = Role.Checkbox, onValueChange = onChange),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(checked, onCheckedChange = null)
    Text(guiText(key), style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun Radio(label: String, selected: Boolean, onSelect: () -> Unit) {
  Row(
    Modifier.defaultMinSize(minHeight = ROW_HEIGHT)
      .selectable(selected, role = Role.RadioButton, onClick = onSelect),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RadioButton(selected, onClick = null)
    Text(label, style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun LabeledRow(key: String, field: @Composable () -> Unit) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text(guiText(key), Modifier.width(LABEL_WIDTH), style = MaterialTheme.typography.bodyMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(PADDING)) { field() }
  }
}

private val LABEL_WIDTH = 280.dp

@Composable
private fun <T> Dropdown(
  key: String,
  current: T,
  choices: List<T>,
  name: (T) -> String,
  enabled: Boolean = true,
  onChoose: (T) -> Unit,
) {
  val label = guiText(key)
  var expanded by remember { mutableStateOf(false) }
  LabeledRow(key) {
    Box {
      OutlinedButton(
        onClick = { expanded = true },
        Modifier.semantics { contentDescription = label },
        enabled = enabled,
      ) {
        Text(name(current), style = MaterialTheme.typography.bodyMedium)
      }
      DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
        choices.forEach { choice ->
          DropdownMenuItem(
            text = { Text(name(choice)) },
            onClick = {
              expanded = false
              onChoose(choice)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun Buttons(
  onReset: () -> Unit,
  onCancel: () -> Unit,
  onSave: () -> Unit,
  focus: FocusRequester,
) {
  // the labels are read outside the lambdas, so that these capture them: the Compose compiler
  // would otherwise keep a lambda without captures in a static field (ArchitectureTest)
  val reset = guiText("settings.reset")
  val cancel = guiText("settings.cancel")
  val save = guiText("settings.save")
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(RELATED, Alignment.End),
  ) {
    OutlinedButton(onClick = onReset) { Text(reset) }
    OutlinedButton(onClick = onCancel) { Text(cancel) }
    Button(onClick = onSave, Modifier.focusRequester(focus)) { Text(save) }
  }
}
