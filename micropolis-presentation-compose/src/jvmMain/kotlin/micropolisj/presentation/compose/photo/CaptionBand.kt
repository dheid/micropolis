package micropolisj.presentation.compose.photo

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.drawText

/** The band below the map picture: paper with a thin rule above and the lines of the caption. */
@Composable
internal fun CaptionBand(layout: CaptionLayout, modifier: Modifier) {
  Canvas(modifier) {
    drawRect(CAPTION_PAPER)
    drawRect(CAPTION_INK, size = Size(size.width, layout.factor.toFloat()))
    drawText(layout.text, topLeft = Offset(layout.margin.toFloat(), layout.padding.toFloat()))
  }
}
