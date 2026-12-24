package micropolisj.presentation.compose.window

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.zIndex
import java.awt.Cursor
import kotlin.math.roundToInt
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The thickness of the divider between a folding part and the main one at 100 %. */
internal const val DIVIDER_THICKNESS: Int = 10

/** The smallest target of a control at 100 %. */

/** How far an arrow key moves a divider, in dp. */
private const val KEY_STEP = 16

/** Where a folding part lies beside the main one. */
internal enum class PartSide(
  /** Whether a drag to the right or down makes the part longer. */
  val growsForward: Boolean,
  /** Whether the divider lies across a row, so that it is dragged sideways. */
  val horizontal: Boolean,
) {
  LEFT(growsForward = true, horizontal = true),
  RIGHT(growsForward = false, horizontal = true),
  BOTTOM(growsForward = false, horizontal = false),
}

/**
 * The [main] content with a [part] beside it on [side], parted by a divider: its arrow folds the
 * part away and back, and dragging it resizes the part, as the [foldingPart] allows. The part would
 * like to be [preferredLength] long; the divider is named [name] for screen readers.
 */
@Composable
internal fun FoldingSplit(
  foldingPart: FoldingPart,
  side: PartSide,
  preferredLength: Dp,
  name: String,
  thickness: Dp,
  part: @Composable () -> Unit,
  main: @Composable () -> Unit,
) {
  // the part is a Java object, so this counter tells Compose that it changed
  var changes by remember { mutableIntStateOf(0) }
  DisposableEffect(foldingPart) {
    val detach = foldingPart.subscribe { changes++ }
    onDispose { detach.run() }
  }
  BoxWithConstraints(Modifier.fillMaxSize()) {
    val available = (if (side.horizontal) maxWidth else maxHeight) - thickness
    val preferred = preferredLength.value.roundToInt()
    val shown =
      remember(changes, preferred, available) {
        foldingPart.shownLength(preferred, available.value.roundToInt()).dp
      }
    val divider: @Composable () -> Unit = {
      Divider(
        DividerLook(side, name, !foldingPart.isFolded, foldingPart.isResizable, thickness),
        shown,
        onDrag = { length ->
          foldingPart.dragTo(length, preferred)
        },
      ) {
        foldingPart.toggle()
      }
    }
    val partBox: @Composable () -> Unit = {
      val size =
        if (side.horizontal) Modifier.width(shown).fillMaxHeight()
        else Modifier.height(shown).fillMaxWidth()
      Box(size, propagateMinConstraints = true) { if (shown > 0.dp) part() }
    }
    when (side) {
      PartSide.LEFT ->
        Row(Modifier.fillMaxSize()) {
          partBox()
          divider()
          Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { main() }
        }
      PartSide.RIGHT ->
        Row(Modifier.fillMaxSize()) {
          Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { main() }
          divider()
          partBox()
        }
      PartSide.BOTTOM ->
        Column(Modifier.fillMaxSize()) {
          Box(Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true) { main() }
          divider()
          partBox()
        }
    }
  }
}

/**
 * How a divider looks: where its part lies, its name, whether the part shows, and whether it is
 * resizable.
 */
internal class DividerLook(
  val side: PartSide,
  val name: String,
  val unfolded: Boolean,
  val resizable: Boolean,
  val thickness: Dp,
)

/**
 * The divider of a folding part that is [shown] long: dragging it tells [onDrag] how long the part
 * would be, and its arrow button runs [onToggle].
 */
@Composable
private fun Divider(look: DividerLook, shown: Dp, onDrag: (Int) -> Unit, onToggle: () -> Unit) {
  val density = LocalDensity.current
  var dragged by remember { mutableFloatStateOf(0f) }
  val state = rememberDraggableState { delta ->
    val step = with(density) { delta.toDp().value }
    dragged += if (look.side.growsForward) step else -step
    onDrag(dragged.roundToInt())
  }
  val bar =
    if (look.side.horizontal) Modifier.width(look.thickness).fillMaxHeight()
    else Modifier.height(look.thickness).fillMaxWidth()
  val cursor =
    if (!look.resizable) Modifier
    else if (look.side.horizontal)
      Modifier.pointerHoverIcon(PointerIcon(Cursor(Cursor.E_RESIZE_CURSOR)))
    else Modifier.pointerHoverIcon(PointerIcon(Cursor(Cursor.S_RESIZE_CURSOR)))
  // above its neighbors, which the target of the arrow reaches into
  // on the bar and on the target of the arrow, because the bar gets no events beyond its bounds
  val drag =
    cursor.draggable(
      state,
      if (look.side.horizontal) Orientation.Horizontal else Orientation.Vertical,
      onDragStarted = { dragged = shown.value },
    )
  Box(
    bar.zIndex(1f).background(MaterialTheme.colorScheme.surfaceVariant).then(drag),
    contentAlignment = Alignment.Center,
  ) {
    FoldArrow(look, shown > 0.dp, drag, { resizeWithKeys(it, look, shown, onDrag) }, onToggle)
  }
}

// the arrow keys drag the focused divider, so that the part resizes without a mouse
private fun resizeWithKeys(
  event: KeyEvent,
  look: DividerLook,
  shown: Dp,
  onDrag: (Int) -> Unit,
): Boolean {
  val (back, forward) =
    if (look.side.horizontal) Key.DirectionLeft to Key.DirectionRight
    else Key.DirectionUp to Key.DirectionDown
  val step =
    when (event.key) {
      back -> -KEY_STEP
      forward -> KEY_STEP
      else -> return false
    }
  val used = look.resizable && event.type == KeyEventType.KeyDown
  if (used) {
    onDrag(shown.value.roundToInt() + if (look.side.growsForward) step else -step)
  }
  return used
}

/**
 * The button on a divider that folds its part away or back, with an arrow pointing the way. Its
 * target is wider than the divider and reaches into the part while it shows ([partShows]), so that
 * the map stays free, and into the main content when the part is gone and the divider lies at the
 * edge of the window.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoldArrow(
  look: DividerLook,
  partShows: Boolean,
  drag: Modifier,
  onResize: (KeyEvent) -> Boolean,
  onToggle: () -> Unit,
) {
  val tip = guiText("fold.tip")
  val color = MaterialTheme.colorScheme.onSurfaceVariant
  // the arrow points where the divider goes: towards the part to fold it, away to unfold it
  val towardsPart = look.unfolded
  val pointsForward = towardsPart != look.side.growsForward
  val target = max(MicropolisTheme.sizes.target, look.thickness)
  // a part that lies before its divider grows forward
  val reach = (target - look.thickness) / 2 * if (look.side.growsForward == partShows) -1 else 1
  val x = if (look.side.horizontal) reach else 0.dp
  val y = if (look.side.horizontal) 0.dp else reach
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
    tooltip = { PlainTooltip { Text(tip) } },
    state = rememberTooltipState(),
    modifier = Modifier.offset(x, y).requiredSize(target),
  ) {
    Box(
      Modifier.size(target)
        .then(drag)
        .focusRing()
        .onKeyEvent(onResize)
        .semantics { contentDescription = look.name }
        .clickable(role = Role.Button, onClick = clicking(onToggle)),
      contentAlignment = Alignment.Center,
    ) {
      // the arrow stays on the divider, though its target does not
      Canvas(Modifier.offset(-x, -y).size(look.thickness)) {
        val arrow = Path()
        val w = size.width
        val h = size.height
        val corners =
          when {
            look.side.horizontal && pointsForward ->
              listOf(
                Offset(w * 0.3f, h * 0.2f),
                Offset(w * 0.8f, h / 2),
                Offset(w * 0.3f, h * 0.8f),
              )
            look.side.horizontal ->
              listOf(
                Offset(w * 0.7f, h * 0.2f),
                Offset(w * 0.2f, h / 2),
                Offset(w * 0.7f, h * 0.8f),
              )
            pointsForward ->
              listOf(
                Offset(w * 0.2f, h * 0.3f),
                Offset(w / 2, h * 0.8f),
                Offset(w * 0.8f, h * 0.3f),
              )
            else ->
              listOf(
                Offset(w * 0.2f, h * 0.7f),
                Offset(w / 2, h * 0.2f),
                Offset(w * 0.8f, h * 0.7f),
              )
          }
        arrow.moveTo(corners[0].x, corners[0].y)
        corners.drop(1).forEach { arrow.lineTo(it.x, it.y) }
        arrow.close()
        drawPath(arrow, color)
      }
    }
  }
}
