package micropolisj.presentation.compose.status

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.foundation.timing.WindDirection
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

// small enough for the line of a caption
private val ARROW_SIZE = 16.dp
private val ARROW_STROKE = 2.5.dp

// the head of the arrow reaches this share of the picture from the tip and to both sides
private const val HEAD_SHARE = 0.4f
private const val QUARTER_TURN = 90f

/** The way the wind blows to and the words for it, which screen readers and the tooltip say. */
public data class WindTexts(val direction: WindDirection, val text: String)

// focusable, so that the keyboard reaches the tooltip of the arrow alone too
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WindIndicator(wind: WindTexts, longest: List<String>, words: Boolean) {
  HoverTip(wind.text, TooltipAnchorPosition.Below) { tipFocus ->
    Column(
      tipFocus.focusRing().focusable().semantics(mergeDescendants = true) {
        contentDescription = wind.text
      }
    ) {
      if (words) {
        // a caption over its value as the neighbors have, with room for every direction
        SlotText(
          wind.text,
          longest,
          TextAlign.Start,
          style = MicropolisTheme.type.caption,
        )
        ValueLine { Arrow(wind.direction) }
      } else {
        Arrow(wind.direction)
      }
    }
  }
}

// as high as a value, so that the words stand in the line of the captions
@Composable
private fun ValueLine(content: @Composable () -> Unit) {
  Box(contentAlignment = Alignment.CenterStart) {
    Text(" ", Modifier.clearAndSetSemantics {}, style = valueStyle())
    content()
  }
}

// drawn, as no glyph of an arrow is certain to be in the fonts of every system
@Composable
private fun Arrow(direction: WindDirection) {
  val color = MaterialTheme.colorScheme.onSurface
  Canvas(Modifier.size(ARROW_SIZE)) {
    // drawn pointing north, then turned
    rotate(
      when (direction) {
        WindDirection.NORTH -> 0f
        WindDirection.EAST -> QUARTER_TURN
        WindDirection.SOUTH -> 2 * QUARTER_TURN
        WindDirection.WEST -> 3 * QUARTER_TURN
      }
    ) {
      val head = size.width * HEAD_SHARE
      val middle = size.width / 2
      drawLine(color, Offset(middle, size.height), Offset(middle, head), ARROW_STROKE.toPx())
      val tip =
        Path().apply {
          moveTo(middle, 0f)
          lineTo(middle + head, head)
          lineTo(middle - head, head)
          close()
        }
      drawPath(tip, color)
    }
  }
}
