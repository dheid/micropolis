package micropolisj.presentation.compose.messages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.notification.MessageKind
import micropolisj.presentation.compose.guiText

private val ICON = 12.dp
private val ICON_TOP = 4.dp
private val LINE = 1.5.dp

// corners of the shapes as shares of the icon, x and y by turns
private val TRIANGLE = floatArrayOf(0.5f, 0f, 1f, 1f, 0f, 1f)
private val DIAMOND = floatArrayOf(0.5f, 0f, 1f, 0.5f, 0.5f, 1f, 0f, 0.5f)
private val STAR =
  floatArrayOf(
    0.5f,
    0f,
    0.65f,
    0.35f,
    1f,
    0.38f,
    0.74f,
    0.62f,
    0.82f,
    1f,
    0.5f,
    0.8f,
    0.18f,
    1f,
    0.26f,
    0.62f,
    0f,
    0.38f,
    0.35f,
    0.35f,
  )
private val PIN = floatArrayOf(0.15f, 0.4f, 0.5f, 0f, 0.85f, 0.4f, 0.5f, 1f)

/** A shape and a color for each kind of message, so that color alone never tells it. */
@Composable
internal fun KindIcon(kind: MessageKind) {
  val scheme = MaterialTheme.colorScheme
  val name = guiText("messages.kind.${kind.name.lowercase(Locale.ROOT)}")
  Icon(name) {
    when (kind) {
      MessageKind.DISASTER -> drawShape(TRIANGLE, scheme.error)
      MessageKind.ALERT -> drawShape(DIAMOND, scheme.error, Stroke(LINE.toPx()))
      MessageKind.MILESTONE -> drawShape(STAR, scheme.primary)
      MessageKind.ADVICE ->
        drawCircle(
          scheme.onSurfaceVariant,
          size.minDimension / 2 - LINE.toPx(),
          style = Stroke(LINE.toPx()),
        )
    }
  }
}

/** Marks a line that leads to a place. */
@Composable
internal fun PlaceIcon(name: String) {
  val color = MaterialTheme.colorScheme.primary
  Icon(name) { drawShape(PIN, color) }
}

@Composable
private fun Icon(name: String, draw: DrawScope.() -> Unit) {
  Canvas(Modifier.padding(top = ICON_TOP).size(ICON).semantics { contentDescription = name }, draw)
}

private fun DrawScope.drawShape(
  corners: FloatArray,
  color: Color,
  style: androidx.compose.ui.graphics.drawscope.DrawStyle =
    androidx.compose.ui.graphics.drawscope.Fill,
) {
  val path = Path()
  path.moveTo(corners[0] * size.width, corners[1] * size.height)
  for (i in 2 until corners.size step 2) {
    path.lineTo(corners[i] * size.width, corners[i + 1] * size.height)
  }
  path.close()
  drawPath(path, color, style = style)
}
