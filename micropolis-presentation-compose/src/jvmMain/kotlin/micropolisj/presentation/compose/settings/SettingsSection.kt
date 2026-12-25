package micropolisj.presentation.compose.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.sharing.RemoveAllModel
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.SettingsChoices
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.client.text.LocalizedNumbers
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// the list of sections takes no more than this, so that the rows keep their room in every language
private val SECTION_LIST_MAX_WIDTH = 200.dp
private val ITEM_SHAPE = RoundedCornerShape(6.dp)

// the tint of the chosen section, light enough that its accent text keeps 4.5 : 1
private const val CHOSEN_TINT = 0.12f

/** The groups of the settings, each shown on its own beside the list of them. */
internal enum class SettingsSection(val key: String) {
  GAME("settings.section.game"),
  DISPLAY("settings.section.display"),
  COMFORT("settings.section.comfort"),
  AUDIO("settings.section.audio"),
  INPUT("settings.section.input"),
  EFFECTS("settings.section.effects");

  /**
   * The rows of this section for [options], which [change] edits; [modes] are those of the city
   * shown and of new cities, [effectQuery] is what the filter of the effects holds, [hintsAgain]
   * whether the player wants to see the read hints again and [onEffectsSample] plays a sample of
   * the effects at their volume.
   */
  @Composable
  fun Rows(
    options: GameOptions,
    smooth: Boolean,
    modes: Set<GameMode>,
    effectQuery: EffectQuery,
    hintsAgain: HintsAgain,
    change: (SettingsModel.() -> Unit) -> Unit,
    onEffectsSample: () -> Unit,
    removeAll: RemoveAllModel?,
  ) {
    when (this) {
      GAME -> GameRows(options, change, removeAll)
      DISPLAY -> DisplayRows(options, smooth, change)
      COMFORT -> ComfortRows(options, hintsAgain, change)
      AUDIO -> AudioRows(options, change, onEffectsSample)
      INPUT -> InputRows(options, change)
      EFFECTS -> EffectRows(options, modes, effectQuery, change)
    }
  }
}

/**
 * The list of the sections [names], the one at the index [chosen] marked by a tint, bold text and
 * the accent color; none is marked where [chosen] is null. [label] names the list for a screen
 * reader, [onChoose] gets the index of the section the player chose.
 */
@Composable
internal fun SectionList(
  label: String,
  names: List<String>,
  chosen: Int?,
  onChoose: (Int) -> Unit,
) {
  Column(
    Modifier.widthIn(max = SECTION_LIST_MAX_WIDTH)
      .padding(end = MicropolisTheme.spacing.m)
      .semantics { contentDescription = label }
      .selectableGroup(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    names.forEachIndexed { index, name -> SectionItem(name, index == chosen) { onChoose(index) } }
  }
}

@Composable
private fun SectionItem(text: String, chosen: Boolean, onChoose: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  Box(
    Modifier.defaultMinSize(minHeight = MicropolisTheme.sizes.control)
      .focusRing()
      .background(
        if (chosen) scheme.primary.copy(alpha = CHOSEN_TINT) else Color.Transparent,
        ITEM_SHAPE,
      )
      .selectable(chosen, role = Role.Tab, onClick = clicking(onChoose))
      .padding(horizontal = MicropolisTheme.spacing.s),
    contentAlignment = Alignment.CenterStart,
  ) {
    // the room of the bold text, so that the dialog does not grow when the section is chosen
    Text(
      text,
      Modifier.alpha(0f).clearAndSetSemantics {},
      style = MicropolisTheme.type.label,
      fontWeight = FontWeight.SemiBold,
    )
    Text(
      text,
      style = MicropolisTheme.type.label,
      fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
      color = if (chosen) scheme.primary else scheme.onSurface,
    )
  }
}

@Composable
private fun GameRows(
  options: GameOptions,
  change: (SettingsModel.() -> Unit) -> Unit,
  removeAll: RemoveAllModel?,
) {
  SegmentedRow(
    "settings.difficulty",
    options.difficulty(),
    SettingsChoices.DIFFICULTIES,
    SettingsChoices::difficultyName,
  ) {
    change { setDifficulty(it) }
  }
  SwitchRow("settings.undo", options.undo()) { change { setUndo(it) } }
  SwitchRow("settings.compare_best_city", options.compareWithBestCity()) {
    change { setCompareWithBestCity(it) }
  }
  SwitchRow("settings.autosave", options.autosave()) { change { setAutosave(it) } }
  SwitchRow("settings.resume_last_city", options.resumeLastCity()) {
    change { setResumeLastCity(it) }
  }
  SwitchRow("settings.pause_in_background", options.pauseInBackground()) {
    change { setPauseInBackground(it) }
  }
  SwitchRow("settings.update_check", options.updateCheck()) { change { setUpdateCheck(it) } }
  // only a game that can publish has the key of the server, which reading the lists needs too
  removeAll?.let {
    SwitchRow("settings.online_scores", options.onlineScores(), "settings.online_scores.hint") { on
      ->
      change { setOnlineScores(on) }
    }
    RemoveAllRow(it)
  }
}

@Composable
private fun DisplayRows(
  options: GameOptions,
  smooth: Boolean,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  // a drop-down like the others of the section, because the names of the themes are too long for a
  // segmented control in the column of the controls
  DropdownRow(
    "settings.theme",
    options.theme(),
    SettingsChoices.THEMES,
    SettingsChoices::themeName,
  ) {
    change { setTheme(it) }
  }
  DropdownRow(
    "settings.language",
    options.language(),
    SettingsChoices.LANGUAGES,
    SettingsChoices::languageName,
  ) {
    change { setLanguage(it) }
  }
  DropdownRow(
    "settings.ui_scale",
    options.uiScale(),
    SettingsChoices.UI_SCALES,
    { SettingsChoices.uiScaleName(it, locale) },
    enabled = SettingsChoices.UI_SCALES.size > 1,
    hintKey = "settings.ui_scale_hint",
  ) {
    change { setUiScale(it) }
  }
  DropdownRow(
    "settings.zoom",
    options.zoom(),
    SettingsChoices.ZOOM_LEVELS,
    Int::toString,
    hintKey = "settings.zoom_hint",
  ) {
    change { setZoom(it) }
  }
  SwitchRow("settings.smooth_scaling", smooth, "settings.smooth_scaling_hint") {
    change { setSmoothScaling(it) }
  }
  SegmentedRow(
    "settings.new_city_mode",
    options.newCityMode(),
    SettingsChoices.GAME_MODES,
    SettingsChoices::gameModeName,
  ) {
    change { setNewCityMode(it) }
  }
  SwitchRow("settings.mini_map_vehicles", options.miniMapVehicles()) {
    change { setMiniMapVehicles(it) }
  }
  SwitchRow("settings.city_class_progress", options.cityClassProgress()) {
    change { setCityClassProgress(it) }
  }
}

@Composable
private fun ComfortRows(
  options: GameOptions,
  hintsAgain: HintsAgain,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  SwitchRow("settings.reduce_motion", options.reducedMotion()) { change { setReducedMotion(it) } }
  DropdownRow(
    "settings.battery_saver",
    options.batterySaver(),
    SettingsChoices.BATTERY_SAVERS,
    SettingsChoices::batterySaverName,
    hintKey = "settings.battery_saver_hint",
  ) {
    change { setBatterySaver(it) }
  }
  SwitchRow("settings.explanations", options.explanations(), "settings.explanations_hint") {
    change { setExplanations(it) }
  }
  SwitchRow("settings.hints", options.hints(), "settings.hints_hint") { change { setHints(it) } }
  val pending = if (hintsAgain.wanted) guiText("settings.show_hints_again_pending") else null
  ActionRow("settings.show_hints_again", pending) { hintsAgain.wanted = true }
  SwitchRow("settings.praise", options.praise()) { change { setPraise(it) } }
  // a safety net like the explanations, found by the player who made a large mistake
  SwitchRow("settings.checkpoint", options.checkpoint()) { change { setCheckpoint(it) } }
}

@Composable
private fun AudioRows(
  options: GameOptions,
  change: (SettingsModel.() -> Unit) -> Unit,
  onEffectsSample: () -> Unit,
) {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  SwitchRow("settings.sound", options.sound()) { change { setSound(it) } }
  SliderRow(
    "settings.effects_volume",
    options.effectsVolume(),
    0..GameOptions.MAX_EFFECTS_VOLUME,
    { LocalizedNumbers.percent(it.toDouble() / GameOptions.MAX_EFFECTS_VOLUME, locale) },
    enabled = options.sound(),
    onRelease = onEffectsSample,
  ) {
    change { setEffectsVolume(it) }
  }
  SwitchRow("settings.tool_sounds", options.toolSounds()) { change { setToolSounds(it) } }
  SwitchRow("settings.interface_sounds", options.interfaceSounds()) {
    change { setInterfaceSounds(it) }
  }
  SwitchRow("settings.ambience", options.ambience(), "settings.ambience_hint") {
    change { setAmbience(it) }
  }
  SliderRow(
    "settings.ambience_volume",
    options.ambienceVolume(),
    0..GameOptions.MAX_AMBIENCE_VOLUME,
    { LocalizedNumbers.percent(it.toDouble() / GameOptions.MAX_AMBIENCE_VOLUME, locale) },
    enabled = options.ambience(),
  ) {
    change { setAmbienceVolume(it) }
  }
  SwitchRow("settings.music", options.music()) { change { setMusic(it) } }
  SliderRow(
    "settings.music_volume",
    options.musicVolume(),
    0..GameOptions.MAX_MUSIC_VOLUME,
    { LocalizedNumbers.percent(it.toDouble() / GameOptions.MAX_MUSIC_VOLUME, locale) },
    enabled = options.music(),
  ) {
    change { setMusicVolume(it) }
  }
  SwitchRow(
    "settings.classic_mode_music",
    options.classicModeMusic(),
    "settings.classic_mode_music_hint",
    enabled = options.music(),
  ) {
    change { setClassicModeMusic(it) }
  }
  SegmentedRow(
    "settings.music_style",
    options.musicStyle(),
    SettingsChoices.MUSIC_STYLES,
    SettingsChoices::musicStyleName,
    enabled = options.music(),
  ) {
    change { setMusicStyle(it) }
  }
}

@Composable
private fun InputRows(options: GameOptions, change: (SettingsModel.() -> Unit) -> Unit) {
  SwitchRow("settings.pie_menu", options.pieMenu()) { change { setPieMenu(it) } }
  DropdownRow(
    "settings.wheel",
    options.wheel(),
    SettingsChoices.WHEEL_MODES,
    SettingsChoices::wheelName,
    hintKey = "settings.wheel_hint",
  ) {
    change { setWheel(it) }
  }
}

/** A thin line at the start of the rows beside the list of sections, which sets them apart. */
@Composable
internal fun Modifier.startDivider(): Modifier {
  val divider = MaterialTheme.colorScheme.outlineVariant
  val line = MicropolisTheme.sizes.divider
  return drawBehind { drawLine(divider, Offset.Zero, Offset(0f, size.height), line.toPx()) }
}
