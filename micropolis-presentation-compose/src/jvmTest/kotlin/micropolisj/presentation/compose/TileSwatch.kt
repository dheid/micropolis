package micropolisj.presentation.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

private const val QUARTER = 16f

/** Four 16x16 squares in four fixed colors; no text, so that every system draws the same pixels. */
@Composable
internal fun TileSwatch() {
  Canvas(Modifier.fillMaxSize()) {
    val square = Size(QUARTER, QUARTER)
    drawRect(Color.Red, Offset(0f, 0f), square)
    drawRect(Color.Green, Offset(QUARTER, 0f), square)
    drawRect(Color.Blue, Offset(0f, QUARTER), square)
    drawRect(Color.Yellow, Offset(QUARTER, QUARTER), square)
  }
}
