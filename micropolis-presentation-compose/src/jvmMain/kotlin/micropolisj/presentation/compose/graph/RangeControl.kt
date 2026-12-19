package micropolisj.presentation.compose.graph

import androidx.compose.runtime.Composable
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.guiText

private val RANGES =
  listOf(TimePeriod.TEN_YEARS to "ten_years", TimePeriod.ONETWENTY_YEARS to "onetwenty_years")

/**
 * The range of the graphs as the segmented control of the other parts of the window: one stop of
 * the Tab key, the arrow keys move the choice.
 */
@Composable
internal fun RangeControl(chosen: TimePeriod, onChoose: (TimePeriod) -> Unit) {
  val names = RANGES.associate { (period, key) -> period to guiText(key) }
  SegmentedChoice(
    RANGES.map { it.first },
    chosen,
    { names.getValue(it) },
    label = names.values.joinToString(" / "),
    onChoose = onChoose,
  )
}
