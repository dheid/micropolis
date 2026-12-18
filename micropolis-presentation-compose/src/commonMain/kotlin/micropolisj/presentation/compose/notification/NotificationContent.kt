package micropolisj.presentation.compose.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val HEADING_PADDING_X = 8.dp
private val HEADING_PADDING_Y = 4.dp
private val SIDE = 4.dp
private val ABOVE_MAP = 8.dp
private val AROUND_TEXT = 8.dp
private val COLUMN_GAP = 8.dp
private val EXCERPT_EDGE = 160.dp
private const val FRAME_ALPHA = 0.35f

/** One line of the table of a queried zone. */
public data class NotificationRow(val label: String, val value: String)

/** The colors of the heading, which tell praise from alarm and from a query. */
public data class NotificationColors(val heading: Color, val onHeading: Color)

/**
 * The notification pane: the [title] in the [colors] of its kind, the [excerpt] of the map in a
 * frame (none for a notice without a place), then the [detail] text or the table of [rows], and a
 * [dismiss] button that calls [onDismiss]. The middle part scrolls, so that nothing is cut off at a
 * large interface size.
 */
@Composable
public fun NotificationContent(
  title: String,
  detail: String,
  rows: List<NotificationRow>,
  dismiss: String,
  colors: NotificationColors,
  onDismiss: () -> Unit,
  excerpt: (@Composable () -> Unit)?,
) {
  Column(Modifier.fillMaxSize()) {
    Text(
      title,
      Modifier.fillMaxWidth()
        .background(colors.heading)
        .padding(horizontal = HEADING_PADDING_X, vertical = HEADING_PADDING_Y)
        .semantics { heading() },
      color = colors.onHeading,
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.titleMedium,
    )
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
      if (excerpt != null) {
        Excerpt(excerpt)
      }
      if (detail.isNotEmpty()) {
        Text(
          detail,
          Modifier.fillMaxWidth().padding(SIDE, AROUND_TEXT).testTag("detail"),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      Table(rows)
    }
    OutlinedButton(onDismiss, Modifier.fillMaxWidth()) { Text(dismiss) }
  }
}

@Composable
private fun Excerpt(excerpt: @Composable () -> Unit) {
  Box(Modifier.fillMaxWidth().padding(SIDE, ABOVE_MAP, SIDE, 0.dp), Alignment.Center) {
    Box(
      Modifier.size(EXCERPT_EDGE)
        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = FRAME_ALPHA)))
        .clearAndSetSemantics {}
    ) {
      excerpt()
    }
  }
}

/**
 * Labels and values side by side. A screen reader reads a line as "label value" once, from the
 * value; the label cell is hidden from it.
 */
@Composable
private fun Table(rows: List<NotificationRow>) {
  if (rows.isEmpty()) {
    return
  }
  Row(Modifier.padding(SIDE, AROUND_TEXT), Arrangement.spacedBy(COLUMN_GAP)) {
    Column {
      rows.forEach { Text(it.label, Modifier.clearAndSetSemantics {}) }
    }
    Column {
      rows.forEach {
        Text(it.value, Modifier.semantics { contentDescription = "${it.label} ${it.value}" })
      }
    }
  }
}
