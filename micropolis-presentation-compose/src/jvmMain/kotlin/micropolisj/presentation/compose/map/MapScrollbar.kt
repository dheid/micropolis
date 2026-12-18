package micropolisj.presentation.compose.map

import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.runtime.State
import micropolisj.presentation.client.map.MapView

/** How far the map is scrolled, as the scroll bar of one axis shows and moves it. */
internal class MapScrollbar(
  private val view: MapView,
  private val shown: State<ViewSnapshot>,
  private val horizontal: Boolean,
) : ScrollbarAdapter {
  override val scrollOffset: Double
    get() = (if (horizontal) shown.value.originX else shown.value.originY).toDouble()

  override val contentSize: Double
    get() =
      shown.value.let {
        (if (horizontal) it.columns * it.tileSize else it.rows * it.tileSize).toDouble()
      }

  override val viewportSize: Double
    get() = (if (horizontal) shown.value.width else shown.value.height).toDouble()

  override suspend fun scrollTo(scrollOffset: Double) {
    if (horizontal) {
      view.scrollTo(scrollOffset.toInt(), view.originY)
    } else {
      view.scrollTo(view.originX, scrollOffset.toInt())
    }
  }
}

/** The part of the map shown at one moment, so that a change of it draws the map again. */
internal data class ViewSnapshot(
  val originX: Int,
  val originY: Int,
  val tileSize: Int,
  val width: Int,
  val height: Int,
  val columns: Int,
  val rows: Int,
) {
  companion object {
    fun of(view: MapView): ViewSnapshot =
      ViewSnapshot(
        view.originX,
        view.originY,
        view.tileSize,
        view.width,
        view.height,
        view.columns,
        view.rows,
      )
  }
}
