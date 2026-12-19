package micropolisj.presentation.compose.prompt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ICON_SIZE = 32.dp
private val SIGN_SIZE = 18.sp

// the outline is drawn with a line of a fifteenth of the icon
private const val STROKE = 1f / 15

/**
 * The icon of a prompt by what it is: a circle for information and questions in the accent color, a
 * triangle for warnings and a circle for errors in the error color, each with its sign, so that the
 * kind shows without color too.
 */
public enum class PromptIcon(internal val sign: String, internal val triangle: Boolean) {
  INFORMATION("i", false),
  QUESTION("?", false),
  WARNING("!", true),
  ERROR("!", false);

  internal val alarming: Boolean
    get() = this == WARNING || this == ERROR
}

/** Draws [icon]; it is decorative, because the message says the same. */
@Composable
internal fun PromptIconImage(icon: PromptIcon) {
  val scheme = MaterialTheme.colorScheme
  val color = if (icon.alarming) scheme.error else scheme.primary
  Box(Modifier.size(ICON_SIZE), contentAlignment = Alignment.Center) {
    Canvas(Modifier.size(ICON_SIZE)) { outline(icon.triangle, color) }
    Text(
      icon.sign,
      Modifier.align(if (icon.triangle) Alignment.BottomCenter else Alignment.Center),
      color = color,
      fontWeight = FontWeight.Bold,
      fontSize = SIGN_SIZE,
    )
  }
}

private fun DrawScope.outline(triangle: Boolean, color: Color) {
  val stroke = Stroke(size.width * STROKE, join = StrokeJoin.Round)
  if (triangle) {
    val inset = stroke.width / 2
    val path =
      Path().apply {
        moveTo(size.width / 2, inset)
        lineTo(size.width - inset, size.height - inset)
        lineTo(inset, size.height - inset)
        close()
      }
    drawPath(path, color, style = stroke)
  } else {
    drawCircle(
      color,
      radius = (size.minDimension - stroke.width) / 2,
      center = Offset(size.width / 2, size.height / 2),
      style = stroke,
    )
  }
}
