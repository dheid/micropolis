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
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val EXCERPT_EDGE = 160.dp
private const val FRAME_ALPHA = 0.35f

/** One line of the table of a queried zone. */
public data class NotificationRow(val label: String, val value: String)

/** The colors of the heading, which tell praise from alarm and from a query. */
public data class NotificationColors(val heading: Color, val onHeading: Color)

/** A button of the notice with its [label], which calls [onClick], such as opening a page. */
public data class NotificationAction(val label: String, val onClick: () -> Unit)

/**
 * The notification pane: the [title] in the [colors] of its kind, the [excerpt] of the map in a
 * frame (none for a notice without a place), then the [detail] text or the table of [rows], and a
 * [dismiss] button that calls [onDismiss]. The middle part scrolls, so that nothing is cut off at a
 * large interface size. A [compact] notice is only as high as its content, instead of filling its
 * place.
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
  action: NotificationAction? = null,
  compact: Boolean = false,
) {
  Column(if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize()) {
    Text(
      title,
      Modifier.fillMaxWidth()
        .background(colors.heading)
        .padding(horizontal = MicropolisTheme.spacing.s, vertical = MicropolisTheme.spacing.xs)
        .semantics { heading() },
      color = colors.onHeading,
      textAlign = TextAlign.Center,
      style = MicropolisTheme.type.heading,
    )
    Column(Modifier.weight(1f, fill = !compact).verticalScroll(rememberScrollState())) {
      if (excerpt != null) {
        Excerpt(excerpt)
      }
      if (detail.isNotEmpty()) {
        Text(
          detail,
          Modifier.fillMaxWidth()
            .padding(MicropolisTheme.spacing.xs, MicropolisTheme.spacing.s)
            .testTag("detail"),
          style = MicropolisTheme.type.body,
        )
      }
      Table(rows)
    }
    if (action != null) {
      OutlinedButton(
        action.onClick,
        Modifier.fillMaxWidth().buttonFocusRing(),
        shape = MicropolisTheme.shapes.button,
      ) {
        Text(action.label)
      }
    }
    OutlinedButton(
      onDismiss,
      Modifier.fillMaxWidth().buttonFocusRing(),
      shape = MicropolisTheme.shapes.button,
    ) {
      Text(dismiss)
    }
  }
}

@Composable
private fun Excerpt(excerpt: @Composable () -> Unit) {
  Box(
    Modifier.fillMaxWidth()
      .padding(
        MicropolisTheme.spacing.xs,
        MicropolisTheme.spacing.s,
        MicropolisTheme.spacing.xs,
        0.dp,
      ),
    Alignment.Center,
  ) {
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
  Row(
    Modifier.padding(MicropolisTheme.spacing.xs, MicropolisTheme.spacing.s),
    Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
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
