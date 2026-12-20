package micropolisj.presentation.compose.effect

import micropolisj.foundation.view.OverlayView

/** A pollution overlay of [columns] by [rows] cells of two tiles with the values of [valueOf]. */
internal class FakePollution(
  private val columns: Int,
  private val rows: Int,
  private val valueOf: (Int, Int) -> Int,
) : OverlayView {
  override fun getCellSize(): Int = 2

  override fun getColumns(): Int = columns

  override fun getRows(): Int = rows

  override fun cellAt(column: Int, row: Int): Int = valueOf(column, row)

  override fun valueAt(xpos: Int, ypos: Int): Int = valueOf(xpos / 2, ypos / 2)
}
