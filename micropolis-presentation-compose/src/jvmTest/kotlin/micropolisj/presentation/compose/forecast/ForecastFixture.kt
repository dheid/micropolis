package micropolisj.presentation.compose.forecast

import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.gameplay.tool.ToolResult
import micropolisj.presentation.client.forecast.Averages
import micropolisj.presentation.client.forecast.Difference
import micropolisj.presentation.client.forecast.FinishedPreview
import micropolisj.presentation.client.forecast.ForecastOutcome
import micropolisj.presentation.client.forecast.Placement

internal val PLACE = CityLocation(10, 10)

internal val PLACEMENT = Placement(MicropolisTool.POLICE, 10, 10, 10, 10, false)

private fun clear(median: Int) = Difference(median, true)

private val LUCK = Difference(240, false)

/** A police station that clearly lowers crime and raises the land value nearby. */
internal fun outcome(unpowered: Difference = LUCK): ForecastOutcome =
  ForecastOutcome(
    ToolResult.SUCCESS,
    LUCK,
    clear(-1200),
    unpowered,
    Averages(clear(5), clear(-12), LUCK),
    Averages(LUCK, LUCK, LUCK),
  )

internal val FINISHED = FinishedPreview(PLACEMENT, outcome())
