package micropolisj.presentation.compose.query

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.jvm.optionals.getOrNull
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.compose.card.ColumnHeadings
import micropolisj.presentation.compose.card.ROW_HEIGHT
import micropolisj.presentation.compose.card.RowName
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the columns fit each word on one line in every language (QueryCardWrapTest)
private val NAME_WIDTH = 160.dp
private val DISTRICT_WIDTH = 142.dp
private val METER_STEP = 9.dp
private val METER_HEIGHT = 8.dp
private val METER_GAP = 3.dp
private val METER_SHAPE = RoundedCornerShape(3.dp)

/**
 * The [levels] of a place, a row for each, beside the averages of its [district], so that the
 * player compares them at a glance; without a district there is only the column of the place.
 */
@Composable
internal fun QueryTable(levels: List<ZoneLevel>, district: ZoneDistrict) {
  Column {
    if (district.levels().isNotEmpty()) {
      ColumnHeadings(
        NAME_WIDTH,
        guiText("query.here"),
        district.heading(),
        DISTRICT_WIDTH,
        "query.district",
      )
    }
    levels.forEach { LevelRow(it, district) }
  }
}

@Composable
private fun LevelRow(level: ZoneLevel, district: ZoneDistrict) {
  val spacing = MicropolisTheme.spacing
  Row(Modifier.heightIn(min = ROW_HEIGHT), verticalAlignment = Alignment.CenterVertically) {
    RowName(level.label(), iconOf(level.measure()), NAME_WIDTH)
    Meter(level)
    Text(
      level.value(),
      Modifier.weight(1f).padding(start = spacing.s, end = spacing.xs),
      style = MicropolisTheme.type.body,
    )
    // a measure without an average, such as the growth, uses the room of both columns
    district.levelOf(level.measure()).getOrNull()?.let { Average(district.heading(), it) }
  }
}

/** The average of the district, which a screen reader hears with the name of the district. */
@Composable
private fun RowScope.Average(district: String, average: ZoneLevel) {
  Text(
    average.value(),
    Modifier.width(DISTRICT_WIDTH).semantics {
      contentDescription = "$district: ${average.value()}"
    },
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    style = MicropolisTheme.type.body,
  )
}

/** The level as filled steps, in the error color for a measure that is bad news when high. */
@Composable
private fun Meter(level: ZoneLevel) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (level.measure().worseWhenHigher()) scheme.error else scheme.primary
  Row(horizontalArrangement = Arrangement.spacedBy(METER_GAP)) {
    repeat(ZoneLevel.STEPS) { step ->
      Box(
        Modifier.size(METER_STEP, METER_HEIGHT)
          .background(if (step < level.step()) fill else scheme.outlineVariant, METER_SHAPE)
      )
    }
  }
}
