package micropolisj.presentation.compose.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private val EXCERPT_HEIGHT = 160.dp
private val BADGE_EDGE = 44.dp
private val BADGE_RING = 4.dp
private val BADGE_ICON = 24.dp

/** Whether a notice shows the preview of the map, which a notice with little room leaves out. */
internal val LocalNoticePreview = compositionLocalOf { true }

// how far the badge and the kind reach up into the excerpt
private val BADGE_OVERLAP = 22.dp

/**
 * The sort of a notice: its [label], the [color] of its badge and label, the color [onColor] of the
 * [icon] on the badge. The icon has its own shape for each sort, so that color alone never tells
 * it.
 */
public data class NotificationKind(
  val label: String,
  val color: Color,
  val onColor: Color,
  val icon: @Composable (color: Color, modifier: Modifier) -> Unit,
)

/** The texts below the title: a [lead] line in bold, the [detail] and the [cause] box. */
public data class NotificationText(
  val detail: String,
  val lead: String = "",
  val causeHeading: String = "",
  val cause: String = "",
)

/** A button of the notice with its [label], which calls [onClick], such as opening a page. */
public data class NotificationAction(val label: String, val onClick: () -> Unit)

/**
 * The notification pane: the [excerpt] of the map over the full width (none for a notice without a
 * place), a badge of the [kind], the [title], the [text] and a [dismiss] button that calls
 * [onDismiss], with the button of the [action] at its right as the main one. Without an action the
 * dismiss button is the main one. The middle part scrolls, so that nothing is cut off at a large
 * interface size. A [compact] notice is only as high as its content, instead of filling its place.
 * The notice on the map leaves the [excerpt] out while it shares a low map with the tutorial.
 */
@Composable
public fun NotificationContent(
  title: String,
  text: NotificationText,
  kind: NotificationKind,
  dismiss: String,
  onDismiss: () -> Unit,
  excerpt: (@Composable () -> Unit)?,
  action: NotificationAction? = null,
  compact: Boolean = false,
) {
  val ground = MaterialTheme.colorScheme.surfaceContainerLowest
  Column((if (compact) Modifier.fillMaxWidth() else Modifier.fillMaxSize()).background(ground)) {
    Column(Modifier.weight(1f, fill = !compact).verticalScroll(rememberScrollState())) {
      if (excerpt != null && LocalNoticePreview.current) {
        Box(Modifier.fillMaxWidth().height(EXCERPT_HEIGHT).clearAndSetSemantics {}) { excerpt() }
        Header(kind, ground, title, overlapping = true)
      } else {
        Header(kind, ground, title, overlapping = false)
      }
      Body(text)
    }
    Buttons(dismiss, onDismiss, action)
  }
}

@Composable
private fun Header(kind: NotificationKind, ground: Color, title: String, overlapping: Boolean) {
  val spacing = MicropolisTheme.spacing
  if (overlapping) {
    Column(Modifier.padding(horizontal = spacing.m), Arrangement.spacedBy(spacing.xs)) {
      Row(
        Modifier.liftedBy(BADGE_OVERLAP),
        Arrangement.spacedBy(spacing.s),
        Alignment.Bottom,
      ) {
        Badge(kind, ground)
        KindLabel(kind)
      }
      Title(title)
    }
  } else {
    Row(
      Modifier.padding(spacing.m, spacing.m, spacing.m, spacing.s),
      Arrangement.spacedBy(spacing.s),
      Alignment.CenterVertically,
    ) {
      Badge(kind, ground)
      Column {
        KindLabel(kind)
        Title(title)
      }
    }
  }
}

// moves a part up and gives up the room it leaves, unlike offset
private fun Modifier.liftedBy(distance: Dp): Modifier = layout { measurable, constraints ->
  val placed = measurable.measure(constraints)
  val lift = distance.roundToPx()
  layout(placed.width, (placed.height - lift).coerceAtLeast(0)) { placed.place(0, -lift) }
}

@Composable
private fun Badge(kind: NotificationKind, ground: Color) {
  Box(
    Modifier.size(BADGE_EDGE + BADGE_RING * 2)
      .background(ground, CircleShape)
      .padding(BADGE_RING)
      .background(kind.color, CircleShape),
    Alignment.Center,
  ) {
    kind.icon(kind.onColor, Modifier.size(BADGE_ICON))
  }
}

@Composable
private fun KindLabel(kind: NotificationKind) {
  Text(kind.label, color = kind.color, style = MicropolisTheme.type.section)
}

@Composable
private fun Title(title: String) {
  Text(
    title,
    Modifier.semantics { heading() },
    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
  )
}

@Composable
private fun Body(text: NotificationText) {
  val spacing = MicropolisTheme.spacing
  Column(
    Modifier.padding(spacing.m, spacing.xs, spacing.m, spacing.s),
    Arrangement.spacedBy(spacing.s),
  ) {
    if (text.lead.isNotEmpty()) {
      Text(text.lead, style = MicropolisTheme.type.body.copy(fontWeight = FontWeight.SemiBold))
    }
    if (text.detail.isNotEmpty()) {
      Text(
        text.detail,
        Modifier.fillMaxWidth().testTag("detail"),
        style = MicropolisTheme.type.body,
      )
    }
    if (text.cause.isNotEmpty()) {
      Cause(text)
    }
  }
}

@Composable
private fun Cause(text: NotificationText) {
  val spacing = MicropolisTheme.spacing
  Column(
    Modifier.fillMaxWidth()
      .background(MaterialTheme.colorScheme.surfaceContainer, MicropolisTheme.shapes.button)
      .padding(spacing.s)
      .testTag("cause"),
    Arrangement.spacedBy(spacing.xs),
  ) {
    Text(
      text.causeHeading,
      Modifier.semantics { heading() },
      color = MaterialTheme.colorScheme.primary,
      style = MicropolisTheme.type.section,
    )
    Text(text.cause, style = MicropolisTheme.type.body)
  }
}

@Composable
private fun Buttons(dismiss: String, onDismiss: () -> Unit, action: NotificationAction?) {
  val spacing = MicropolisTheme.spacing
  FlowRow(
    Modifier.fillMaxWidth().padding(spacing.m, spacing.s),
    Arrangement.spacedBy(spacing.s, Alignment.End),
  ) {
    if (action == null) {
      MainButton(dismiss, onDismiss)
    } else {
      OutlinedButton(
        clicking(onDismiss),
        Modifier.buttonFocusRing(),
        shape = MicropolisTheme.shapes.button,
      ) {
        Text(dismiss)
      }
      MainButton(action.label, action.onClick)
    }
  }
}

@Composable
private fun MainButton(label: String, onClick: () -> Unit) {
  Button(clicking(onClick), Modifier.buttonFocusRing(), shape = MicropolisTheme.shapes.button) {
    Text(label)
  }
}
