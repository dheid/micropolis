package micropolisj.presentation.compose.minimap

import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.OverlayView
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.minimap.YearStartOverlays

private const val YEAR = 48
private const val CELL = 2
private const val START = 100

/** A land value that is the same everywhere until [rise] changes it by a pattern. */
internal class ChangingLandValue : OverlayView {
  private var changed = false

  fun rise() {
    changed = true
  }

  override fun getCellSize(): Int = CELL

  override fun getColumns(): Int = GOLDEN_WIDTH / CELL

  override fun getRows(): Int = GOLDEN_HEIGHT / CELL

  // the changes run from a fall of 50 to a rise of 50, small ones among them
  override fun cellAt(column: Int, row: Int): Int =
    if (changed) START + Math.floorMod(column * 29 + row * 43, 101) - 50 else START

  override fun valueAt(xpos: Int, ypos: Int): Int = cellAt(xpos / CELL, ypos / CELL)
}

/** A city whose year can be turned by hand, for what the maps of change remember. */
internal class ChangingYear {
  private val landValue = ChangingLandValue()
  private val listeners = mutableListOf<CityListener>()
  private var week = 0
  val city: MapSource = goldenMap(landValue = landValue)

  fun follow(yearStart: YearStartOverlays) {
    val events =
      object : CityEventSource {
        override fun subscribe(listener: CityListener) {
          listeners.add(listener)
        }

        override fun unsubscribe(listener: CityListener) {
          listeners.remove(listener)
        }
      }
    yearStart.follow(city, events) { week }
  }

  fun turn() {
    week += YEAR
    listeners.toList().forEach { it.evaluationChanged() }
  }

  fun change() {
    landValue.rise()
  }
}
