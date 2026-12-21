package micropolisj.presentation.compose.settings

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.GpuUse
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.client.settingspanel.EffectFilter
import micropolisj.presentation.client.settingspanel.EffectListHeight
import micropolisj.presentation.client.settingspanel.SettingsChoices
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The height the dialog may have at most (the room of the screen), which the list of effects shares
 * with the rest of the dialog; unspecified where nothing limits it.
 */
internal val LocalDialogHeight = compositionLocalOf { Dp.Unspecified }

// the scrollbar does not cover the switches
private val SCROLLBAR_ROOM = 12.dp

/**
 * The effects of the modern mode: the quality, a filter field and one switch for every [MapEffect],
 * in the order of the constants, so that a new effect shows up here by itself. The switches are
 * disabled, with a note above them, while no [effectsOn] (the modern mode is not chosen). Without a
 * GPU a row says what the effect does then. The filter narrows the switches down; the quality
 * stays.
 */
@Composable
internal fun EffectRows(
  options: GameOptions,
  effectsOn: Boolean,
  query: EffectQuery,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  val gpu = LocalGpuRendering.current
  val dialogHeight = LocalDialogHeight.current
  val listHeight =
    if (dialogHeight.isSpecified) EffectListHeight.forAvailableHeight(dialogHeight.value.toInt())
    else EffectListHeight.MINIMUM
  val filter = EffectFilter(query.text, LocalGuiLocale.current)
  val shown = filter.apply(MapEffect.entries, effectTexts(gpu))
  if (!effectsOn) {
    Text(
      guiText("settings.effects.classic_hint"),
      Modifier.padding(bottom = MicropolisTheme.spacing.xs),
      style = MicropolisTheme.type.caption,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
  EffectQualityRow(options, change)
  FilterField(query.text) { query.text = it }
  EffectList(shown, options, effectsOn, gpu, listHeight, change)
}

/** The texts a filter looks in for every effect: its name and the note below it, if any. */
@Composable
private fun effectTexts(gpu: Boolean): (MapEffect) -> List<String> {
  val texts =
    MapEffect.entries.associateWith { effect ->
      listOfNotNull(guiText(effect.textKey()), gpuHintKey(effect, gpu)?.let { guiText(it) })
    }
  return { effect -> texts.getValue(effect) }
}

/**
 * The switches of [effects], in a list that scrolls in its own part, with a scrollbar that shows
 * that there is more; a focused switch scrolls into view. The list keeps its [height] while the
 * filter leaves few rows, so that the dialog does not jump while the player types.
 */
@Composable
private fun EffectList(
  effects: List<MapEffect>,
  options: GameOptions,
  effectsOn: Boolean,
  gpu: Boolean,
  height: Int,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  val scroll = rememberScrollState()
  Box(Modifier.height(height.dp).testTag("effects")) {
    Column(Modifier.verticalScroll(scroll).padding(end = SCROLLBAR_ROOM)) {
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
          effect.textKey(),
          options.effectsOn().contains(effect),
          gpuHintKey(effect, gpu),
          effectsOn,
        ) {
          change { setEffect(effect, it) }
        }
      }
    }
    if (scroll.maxValue > 0) {
      VerticalScrollbar(
        rememberScrollbarAdapter(scroll),
        Modifier.align(Alignment.CenterEnd).fillMaxHeight().testTag("effects-scrollbar"),
      )
    }
  }
}

/**
 * The field in which the player types what to look for, with a button that clears it. Escape clears
 * the text, too, and only closes the dialog when the field is empty.
 */
@Composable
private fun FilterField(query: String, onChange: (String) -> Unit) {
  val clear = guiText("settings.effects.filter_clear")
  OutlinedTextField(
    query,
    onChange,
    Modifier.fillMaxWidth(),
    label = { Text(guiText("settings.effects.filter")) },
    placeholder = { Text(guiText("settings.effects.filter_placeholder")) },
    trailingIcon =
      if (query.isEmpty()) null
      else {
        {
          Box(
            Modifier.size(MicropolisTheme.sizes.target)
              .focusRing(MicropolisTheme.shapes.control)
              .clickable(role = Role.Button, onClickLabel = clear) { onChange("") }
              .semantics { contentDescription = clear },
            contentAlignment = Alignment.Center,
          ) {
            // a cross, which shows that the text goes away, without an icon library
            Text("✕", style = MicropolisTheme.type.label)
          }
        }
      },
    singleLine = true,
  )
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

/** The key of the note that says what happens without a GPU, if the game draws without one. */
private fun gpuHintKey(effect: MapEffect, gpu: Boolean): String? =
  when {
    gpu -> null
    effect.gpuUse == GpuUse.REQUIRED -> "settings.effects.needs_gpu_hint"
    effect.gpuUse == GpuUse.IMPROVES -> "settings.effects.simpler_hint"
    else -> null
  }
