package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.CityOverlays
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.OverlayView
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.tool.MicropolisTool

/** The density of the traffic everywhere. */
private class SameDensity(private val value: () -> Int) : OverlayView {
  override fun getCellSize(): Int = 1

  override fun getColumns(): Int = 1

  override fun getRows(): Int = 1

  override fun cellAt(column: Int, row: Int): Int = value()

  override fun valueAt(xpos: Int, ypos: Int): Int = value()
}

/** A city with a long road from [x] and [y] on which the traffic is as dense as [density]. */
internal fun roadCity(density: Int, x: Int = 2, y: Int = 2): MapSource =
  changingRoadCity(x, y) { density }

/** The road city with a wide road of the modern mode. */
internal fun wideRoadCity(density: Int): MapSource {
  val city = City(Random(7))
  city.settings.setMode(GameMode.MODERN)
  city.budget.totalFunds = 1_000_000
  MicropolisTool.WIDE_ROADS.beginStroke(city.toolTarget, 2, 2).apply { dragTo(20, 2) }.apply()
  return city.withTraffic { density }
}

/** The road city with a traffic that changes. */
internal fun changingRoadCity(x: Int = 2, y: Int = 2, density: () -> Int): MapSource {
  val city = City(Random(7))
  city.budget.totalFunds = 1_000_000
  MicropolisTool.ROADS.beginStroke(city.toolTarget, x, y).apply { dragTo(x + 18, y) }.apply()
  return city.withTraffic(density)
}

private fun City.withTraffic(density: () -> Int): MapSource {
  val source = mapSource
  val overlays = source.overlays()
  return MapSource(
    source.tiles(),
    CityOverlays(
      overlays.pollution(),
      overlays.crime(),
      overlays.populationDensity(),
      overlays.growthRate(),
      overlays.fireCoverage(),
      overlays.policeCoverage(),
      overlays.landValue(),
      SameDensity(density),
      overlays.center(),
    ),
    source.sprites(),
    source.events(),
    { WindDirection.EAST },
  )
}
