package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The type of a value of the status bar. */
@Composable
internal fun valueStyle(): TextStyle =
  MicropolisTheme.type.value.copy(fontWeight = FontWeight.SemiBold)

/**
 * A value in tabular figures in a slot as wide as the widest of its [longest] forms, so that what
 * follows does not move when the value changes.
 */
@Composable
internal fun SlotText(
  value: String,
  longest: List<String>,
  align: TextAlign,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  style: TextStyle = valueStyle(),
) {
  val measurer = rememberTextMeasurer()
  val density = LocalDensity.current
  val width =
    remember(longest, style, density) {
      with(density) { (longest.maxOfOrNull { measurer.measure(it, style).size.width } ?: 0).toDp() }
    }
  Text(
    value,
    modifier.widthIn(min = width),
    textAlign = align,
    style = style,
    color = color,
    maxLines = 1,
  )
}
