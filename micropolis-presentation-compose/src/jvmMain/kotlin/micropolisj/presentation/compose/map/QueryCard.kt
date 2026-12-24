package micropolisj.presentation.compose.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneExplanation
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room between the queried place and its card
private val CARD_GAP = 12.dp
// wide enough for each level on one line in every language, so that the card stays low
private val CARD_WIDTH = 440.dp
private val CARD_SHADOW = 6.dp
private val METER_STEP = 14.dp
private val METER_HEIGHT = 6.dp
private val LABEL_WIDTH = 144.dp

/**
 * The answer of the last query of [board], as a card on the map beside its place, which keeps an
 * outline in the accent; the card follows the map in [view], tiles [pixelScale] screen pixels per
 * pixel of the map, and stays within it.
 */
@Composable
internal fun QueryOverlay(board: ZoneQueryBoard, view: State<ViewSnapshot>, pixelScale: Float) {
  val answer by
    rememberModelState(
      board,
      read = { it.answer().orElse(null) },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val shown = answer ?: return
  // read only while a card is open, so that a scroll composes nothing without one
  val part = view.value
  val tile = part.tileSize * pixelScale
  val left = (shown.x * part.tileSize - part.originX) * pixelScale
  val top = (shown.y * part.tileSize - part.originY) * pixelScale
  val gap = with(LocalDensity.current) { CARD_GAP.toPx() }
  Box(Modifier.fillMaxSize()) {
    Box(
      Modifier.offset { IntOffset(left.roundToInt(), top.roundToInt()) }
        .size(with(LocalDensity.current) { tile.toDp() })
        .border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary)
    )
    QueryCard(
      shown,
      board::dismiss,
      Modifier.layout { measurable, constraints ->
        val card = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
          // beside the place, on its left where the right has no room, and always on the map
          val right = left + tile + gap
          val x = if (right + card.width <= constraints.maxWidth) right else left - gap - card.width
          val y = top + tile / 2 - card.height / 2
          card.place(
            x.roundToInt().coerceIn(0, (constraints.maxWidth - card.width).coerceAtLeast(0)),
            y.roundToInt().coerceIn(0, (constraints.maxHeight - card.height).coerceAtLeast(0)),
          )
        }
      },
    )
  }
}

/**
 * The card of [answer]: the building as its title, then its levels, each with a meter, and below
 * them the averages of its district, the causes of what is wrong with what to do about them and
 * what is good about the place.
 */
@Composable
internal fun QueryCard(answer: ZoneAnswer, onClose: () -> Unit, modifier: Modifier = Modifier) {
  val spacing = MicropolisTheme.spacing
  Surface(
    modifier.width(CARD_WIDTH).testTag("query.card"),
    shape = MicropolisTheme.shapes.surface,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shadowElevation = CARD_SHADOW,
  ) {
    Column(
      Modifier.verticalScroll(rememberScrollState())
        .padding(start = spacing.m, end = spacing.s, top = spacing.s, bottom = spacing.m),
      verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(answer.title(), Modifier.weight(1f), style = MicropolisTheme.type.section)
        val close = guiText("query.close")
        IconButton(
          onClick = clicking(onClose),
          modifier =
            Modifier.size(MicropolisTheme.sizes.control)
              .focusRing(MicropolisTheme.shapes.button)
              .semantics { contentDescription = close },
        ) {
          Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      answer.levels().forEach { LevelRow(it) }
      if (answer.district().levels().isNotEmpty()) {
        District(answer.district())
      }
      if (answer.explanations().isNotEmpty()) {
        Explanations(answer.explanations())
      }
      if (answer.strengths().isNotEmpty()) {
        Strengths(answer.strengths())
      }
      if (answer.note().isNotEmpty()) {
        Note(answer.note())
      }
    }
  }
}

/**
 * The averages of the district of the place in words, without meters, so that they stay apart from
 * the levels of the tile and take few lines.
 */
@Composable
private fun District(district: ZoneDistrict) {
  val spacing = MicropolisTheme.spacing
  Column(Modifier.padding(end = spacing.s, top = spacing.xs).testTag("query.district")) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Text(
      district.heading(),
      Modifier.padding(top = spacing.xs),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.caption,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
      district.levels().forEach {
        Text("${it.label()}: ${it.value()}", style = MicropolisTheme.type.caption)
      }
    }
  }
}

/** Why the place is as it is, each cause with what the player can do about it. */
@Composable
private fun Explanations(explanations: List<ZoneExplanation>) {
  val spacing = MicropolisTheme.spacing
  Column(
    Modifier.padding(end = spacing.s, top = spacing.xs).testTag("query.why"),
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    Text(
      guiText("query.why"),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.caption,
    )
    explanations.forEach {
      Text(it.cause(), style = MicropolisTheme.type.body)
      Text(
        it.action(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MicropolisTheme.type.caption,
      )
    }
  }
}

/** What is good about the place, so that the player knows what to look for elsewhere. */
@Composable
private fun Strengths(strengths: List<String>) {
  val spacing = MicropolisTheme.spacing
  Column(
    Modifier.padding(end = spacing.s, top = spacing.xs).testTag("query.strengths"),
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    Text(
      guiText("query.strengths"),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.caption,
    )
    strengths.forEach { Text(it, style = MicropolisTheme.type.body) }
  }
}

/** What the query did besides showing the card, announced to a screen reader. */
@Composable
private fun Note(note: String) {
  Text(
    note,
    Modifier.padding(end = MicropolisTheme.spacing.s, top = MicropolisTheme.spacing.xs).semantics {
      liveRegion = LiveRegionMode.Polite
    },
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    style = MicropolisTheme.type.caption,
  )
}

@Composable
private fun LevelRow(level: ZoneLevel) {
  Row(
    Modifier.padding(end = MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      level.label(),
      Modifier.width(LABEL_WIDTH).padding(end = MicropolisTheme.spacing.s),
      style = MicropolisTheme.type.caption,
    )
    Text(level.value(), Modifier.weight(1f), style = MicropolisTheme.type.body)
    Meter(level)
  }
}

/** The level as filled steps, in the error color for a measure that is bad news when high. */
@Composable
private fun Meter(level: ZoneLevel) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (level.worseWhenHigher()) scheme.error else scheme.primary
  Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
    repeat(ZoneLevel.STEPS) { step ->
      Box(
        Modifier.size(METER_STEP, METER_HEIGHT)
          .background(
            if (step < level.step()) fill else scheme.outlineVariant,
            RoundedCornerShape(METER_HEIGHT / 2),
          )
      )
    }
  }
}
