package micropolisj.presentation.compose.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.forecast.ForecastMeasure
import micropolisj.presentation.client.forecast.ForecastRow
import micropolisj.presentation.client.forecast.ForecastValue
import micropolisj.presentation.client.forecast.Verdict
import micropolisj.presentation.client.query.ZoneMeasure
import micropolisj.presentation.compose.LocalWarningColor
import micropolisj.presentation.compose.card.CHECK_ICON
import micropolisj.presentation.compose.card.ColumnHeadings
import micropolisj.presentation.compose.card.LineIcon
import micropolisj.presentation.compose.card.ROW_HEIGHT
import micropolisj.presentation.compose.card.RowName
import micropolisj.presentation.compose.card.WARNING_ICON
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.query.iconOf
import micropolisj.presentation.compose.theme.MicropolisTheme

// the columns fit each word on one line in every language (ForecastCardWrapTest)
private val NAME_WIDTH = 216.dp
private val CITY_WIDTH = 200.dp
private const val WALLET_ICON = "M2.5 5h11v8h-11zM2.5 5L11 2.5V5M10.5 9h0.5"
private const val BOLT_ICON = "M9 2L4 9h4l-1 5l5-7H8z"

/** The [rows] of a forecast: what changes near the place and what changes in the whole city. */
@Composable
internal fun ForecastTable(rows: List<ForecastRow>) {
  val around = guiText("preview.around")
  val city = guiText("preview.city")
  Column {
    ColumnHeadings(NAME_WIDTH, around, city, CITY_WIDTH, "preview.columns")
    rows.forEach {
      Row(Modifier.heightIn(min = ROW_HEIGHT), verticalAlignment = Alignment.CenterVertically) {
        val name = guiText(it.measure().labelKey)
        RowName(name, iconOf(it.measure()), NAME_WIDTH)
        val near = Modifier.weight(1f)
        it.around()?.let { value -> Change(around, value, near) } ?: Column(near) {}
        Change(city, it.city(), Modifier.width(CITY_WIDTH))
      }
    }
  }
}

/** A change after the sign that says whether it is good news; a screen reader hears it in words. */
@Composable
private fun Change(column: String, value: ForecastValue, modifier: Modifier) {
  val spoken = "$column: ${spoken(value)}"
  val unclear = value.verdict() == Verdict.UNCLEAR
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier.clearAndSetSemantics { contentDescription = spoken },
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val size = Modifier.size(MicropolisTheme.sizes.smallIcon)
    when (value.verdict()) {
      Verdict.BETTER -> LineIcon(CHECK_ICON, scheme.tertiary, size)
      Verdict.WORSE -> LineIcon(WARNING_ICON, LocalWarningColor.current, size)
      Verdict.UNCLEAR -> {}
    }
    Text(
      value.text(),
      color = if (unclear) scheme.onSurfaceVariant else scheme.onSurface,
      style = if (unclear) MicropolisTheme.type.caption else MicropolisTheme.type.body,
    )
  }
}

/** The change with its judgement in words, as a screen reader says it. */
@Composable
internal fun spoken(value: ForecastValue): String =
  when (value.verdict()) {
    Verdict.BETTER -> "${value.text()}, ${guiText("preview.better")}"
    Verdict.WORSE -> "${value.text()}, ${guiText("preview.worse")}"
    Verdict.UNCLEAR -> value.text()
  }

private fun iconOf(measure: ForecastMeasure): String =
  when (measure) {
    ForecastMeasure.LAND_VALUE -> iconOf(ZoneMeasure.VALUE)
    ForecastMeasure.CRIME -> iconOf(ZoneMeasure.CRIME)
    ForecastMeasure.POLLUTION -> iconOf(ZoneMeasure.POLLUTION)
    ForecastMeasure.POPULATION -> iconOf(ZoneMeasure.VISITS)
    ForecastMeasure.FUNDS -> WALLET_ICON
    ForecastMeasure.UNPOWERED_ZONES -> BOLT_ICON
  }
