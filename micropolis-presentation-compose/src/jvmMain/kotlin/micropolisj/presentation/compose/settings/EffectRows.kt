package micropolisj.presentation.compose.settings

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.GpuUse
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.client.settingspanel.SettingsModel
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.theme.MicropolisTheme

// about five rows; with the title and the margins the dialog keeps the height of the longest
// section
private val LIST_MAX_HEIGHT = 210.dp

// the scrollbar does not cover the switches
private val SCROLLBAR_ROOM = 12.dp

/**
 * One switch for every [MapEffect], in the order of the constants, so that a new effect shows up
 * here by itself. They are disabled, with a note above them, while no [effectsOn] (the modern mode
 * is not chosen). Without a GPU a row says what the effect does then.
 */
@Composable
internal fun EffectRows(
  options: GameOptions,
  effectsOn: Boolean,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  val gpu = LocalGpuRendering.current
  val scroll = rememberScrollState()
  // the list is long, so it scrolls in its own part, with a scrollbar that shows that there is
  // more;
  // a focused switch scrolls into view
  Box(Modifier.heightIn(max = LIST_MAX_HEIGHT).testTag("effects")) {
    Column(Modifier.verticalScroll(scroll).padding(end = SCROLLBAR_ROOM)) {
      EffectSwitches(options, effectsOn, gpu, change)
    }
    if (scroll.maxValue > 0) {
      VerticalScrollbar(
        rememberScrollbarAdapter(scroll),
        Modifier.align(Alignment.CenterEnd).fillMaxHeight().testTag("effects-scrollbar"),
      )
    }
  }
}

@Composable
private fun EffectSwitches(
  options: GameOptions,
  effectsOn: Boolean,
  gpu: Boolean,
  change: (SettingsModel.() -> Unit) -> Unit,
) {
  if (!effectsOn) {
    Text(
      guiText("settings.effects.classic_hint"),
      Modifier.padding(bottom = MicropolisTheme.spacing.xs),
      style = MicropolisTheme.type.caption,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
  MapEffect.entries.forEach { effect ->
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

/** The key of the note that says what happens without a GPU, if the game draws without one. */
private fun gpuHintKey(effect: MapEffect, gpu: Boolean): String? =
  when {
    gpu -> null
    effect.gpuUse == GpuUse.REQUIRED -> "settings.effects.needs_gpu_hint"
    effect.gpuUse == GpuUse.IMPROVES -> "settings.effects.simpler_hint"
    else -> null
  }
