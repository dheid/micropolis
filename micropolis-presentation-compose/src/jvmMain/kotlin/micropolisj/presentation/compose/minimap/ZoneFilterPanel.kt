// the place under the pointer, in tiles of the small map

package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import micropolisj.foundation.view.FilterValue
import micropolisj.foundation.view.ValueRange
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.slider.ValueSlider
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val ALL_POSITIONS = 0

/**
 * The sliders of the zone filter map, a minimum and a maximum for each value, as in the original: a
 * minimum above its maximum switches the value off. [change] takes the filter with the moved bound.
 */
@Composable
internal fun ZoneFilterPanel(filter: ZoneFilter, change: (ZoneFilter) -> Unit) {
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    for (value in FilterValue.entries) {
      RangeSliders(value, filter.range(value)) { change(filter.with(value, it)) }
    }
    OutlinedButton(
      onClick = clicking { change(ZoneFilter.open()) },
      modifier = Modifier.buttonFocusRing(),
      enabled = filter != ZoneFilter.open(),
    ) {
      Text(guiText("filter.reset"))
    }
  }
}

/** The range of one value as text, so that it does not depend on the look of the sliders. */
@Composable
private fun rangeText(value: FilterValue, name: String, range: ValueRange): String =
  when {
    range.isOff || range == value.fullRange() -> guiText("filter.any", name)
    range.maximum() >= value.highest -> guiText("filter.from", name, range.minimum())
    else -> guiText("filter.range", name, range.minimum(), range.maximum())
  }

@Composable
private fun RangeSliders(value: FilterValue, range: ValueRange, change: (ValueRange) -> Unit) {
  val name = guiText("menu.overlays.${value.mapState}")
  val scale = value.lowest..value.highest
  Column {
    Text(rangeText(value, name, range), style = MicropolisTheme.type.label)
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      ValueSlider(
        guiText("filter.minimum", name),
        range.minimum(),
        scale,
        range.minimum().toString(),
        ALL_POSITIONS,
        { change(ValueRange(it, range.maximum())) },
        Modifier.weight(1f),
      )
      ValueSlider(
        guiText("filter.maximum", name),
        range.maximum(),
        scale,
        range.maximum().toString(),
        ALL_POSITIONS,
        { change(ValueRange(range.minimum(), it)) },
        Modifier.weight(1f),
      )
    }
  }
}
