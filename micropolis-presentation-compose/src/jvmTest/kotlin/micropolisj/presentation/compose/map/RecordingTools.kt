package micropolisj.presentation.compose.map

import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.chalk.ChalkBoard
import micropolisj.presentation.client.chalk.ChalkPen
import micropolisj.presentation.client.tool.PointerTools

/** Tools that write down what the map asks of them. */
internal class RecordingTools : PointerTools {
  val calls: MutableList<String> = mutableListOf()

  override fun showAt(x: Int, y: Int) {
    calls.add("show $x,$y")
  }

  override fun beginAt(x: Int, y: Int) {
    calls.add("begin $x,$y")
  }

  override fun drawTo(x: Int, y: Int) {
    calls.add("draw $x,$y")
  }

  override fun finishDrawing() {
    calls.add("finish")
  }

  override fun isDrawing(): Boolean = false

  override fun query(at: CityLocation) {
    calls.add("query ${at.x},${at.y}")
  }

  override fun queryNext(at: CityLocation) {
    calls.add("query next ${at.x},${at.y}")
  }

  override fun getPen(): ChalkPen = ChalkPen(ChalkBoard())

  override fun setStraightLine(straightLine: Boolean) {
    // a straight line changes nothing that these tests look at
  }

  override fun setBulldozing(bulldozing: Boolean) {
    // bulldozing changes nothing that these tests look at
  }
}
