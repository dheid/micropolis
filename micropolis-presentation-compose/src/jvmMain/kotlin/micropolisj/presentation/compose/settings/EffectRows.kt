package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.setting.EffectTexts
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.GpuUse
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.client.settingspanel.EffectFilter
import micropolisj.presentation.client.settingspanel.EffectListHeight
import micropolisj.presentation.client.settingspanel.SettingsChoices
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The height the dialog may have at most (the room of the screen), which the list of effects shares
 * with the rest of the dialog; unspecified where nothing limits it.
 */
internal val LocalDialogHeight = compositionLocalOf { Dp.Unspecified }

/**
 * The effects of the modern mode: the quality, a filter field and one switch for every [MapEffect],
 * in the order of the constants, so that a new effect shows up here by itself. A switch is disabled
 * while the mode of the effect is not one of the [modes] of the city shown and of new cities; a
 * note above them says so where the modern one is missing. Without a GPU a row says what the effect
 * does then. The filter narrows the switches down; the quality stays.
 */
@Composable
internal fun EffectRows(
  options: GameOptions,
  modes: Set<GameMode>,
  query: EffectQuery,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  val gpu = LocalGpuRendering.current
  val dialogHeight = LocalDialogHeight.current
  val listHeight =
    if (dialogHeight.isSpecified) EffectListHeight.forAvailableHeight(dialogHeight.value.toInt())
    else EffectListHeight.MINIMUM
  val filter = EffectFilter(query.text, LocalGuiLocale.current)
  val shown = filter.apply(EffectSwitch.all(), effectTexts(modes, gpu))
  EffectQualityRow(options, change)
  FilterField(
    query.text,
    placeholder = guiText("settings.effects.filter_placeholder"),
    clear = guiText("settings.effects.filter_clear"),
    label = guiText("settings.effects.filter"),
  ) {
    query.text = it
  }
  // the note takes its room from the list, so that the dialog keeps its size when it comes
  Column(Modifier.height(listHeight.dp)) {
    if (GameMode.MODERN !in modes) {
      Text(
        guiText("settings.effects.classic_hint"),
        Modifier.padding(bottom = MicropolisTheme.spacing.xs),
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    EffectList(shown, options, modes, gpu, Modifier.weight(1f), change)
  }
}

/** The texts a filter looks in for every effect: its name and the note below it, if any. */
@Composable
private fun effectTexts(modes: Set<GameMode>, gpu: Boolean): (EffectSwitch) -> List<String> {
  val texts =
    EffectSwitch.all().associateWith { effect ->
      listOfNotNull(
        guiText(EffectTexts.textKeyOf(effect)),
        hintKey(effect, modes, gpu)?.let { guiText(it) },
      )
    }
  return { effect -> texts.getValue(effect) }
}

/**
 * The switches of [effects], in a list that scrolls in its own part, with a scrollbar that shows
 * that there is more; a focused switch scrolls into view. The list keeps its height while the
 * filter leaves few rows, so that the dialog does not jump while the player types.
 */
@Composable
private fun EffectList(
  effects: List<EffectSwitch>,
  options: GameOptions,
  modes: Set<GameMode>,
  gpu: Boolean,
  modifier: Modifier,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  ScrollingList(modifier, "effects") {
    if (effects.isEmpty()) {
      Text(
        guiText("settings.effects.no_match"),
        Modifier.padding(vertical = MicropolisTheme.spacing.s),
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    effects.forEach { effect ->
      SwitchRow(
        EffectTexts.textKeyOf(effect),
        options.effectsOn().contains(effect),
        hintKey(effect, modes, gpu),
        enabled = effect.mode in modes,
      ) {
        change { setEffect(effect, it) }
      }
    }
  }
}

/** The quality of the effects, which the single switches below it refine to a custom choice. */
@Composable
private fun EffectQualityRow(options: GameOptions, change: (SettingsModel.() -> Unit) -> Unit) {
  SegmentedRow(
    "settings.effect_quality",
    options.effectQuality(),
    SettingsChoices.EFFECT_QUALITIES,
    SettingsChoices::effectQualityName,
    hintKey = "settings.effect_quality_hint",
  ) {
    change { setEffectQuality(it) }
  }
}

/** The key of the note below an effect that is not shown, or not as it could be, if any. */
private fun hintKey(effect: EffectSwitch, modes: Set<GameMode>, gpu: Boolean): String? =
  if (effect.mode == GameMode.CLASSIC && GameMode.CLASSIC !in modes)
    "settings.effects.classic_only_hint"
  else gpuHintKey(effect, gpu)

/** The key of the note that says what happens without a GPU, if the game draws without one. */
private fun gpuHintKey(effect: EffectSwitch, gpu: Boolean): String? =
  when {
    gpu -> null
    effect.gpuUse == GpuUse.REQUIRED -> "settings.effects.needs_gpu_hint"
    effect.gpuUse == GpuUse.IMPROVES -> "settings.effects.simpler_hint"
    else -> null
  }
