package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.client.sidepanel.SidePanelView
import micropolisj.presentation.compose.evaluation.EvaluationScreen
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.messages.MessagesScreen
import micropolisj.presentation.compose.minimap.MiniMapScreen
import micropolisj.presentation.compose.notification.NotificationScreen
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/** How far the arrow keys move the divider below the messages, in dp. */
private const val KEY_STEP = 16

/** How high the bar of the divider is, drawn in the middle of its target. */
private val DIVIDER_HEIGHT = 8.dp

/**
 * The side panel: the mini map on top, below it the messages, and the evaluation under them. A
 * notification takes the place of the messages while it is open. The mini map and the evaluation
 * fold away with the arrow on their bar, and the divider below the messages moves by dragging it or
 * with the arrow keys; [state] keeps where they are.
 */
@Composable
internal fun SidePanelScreen(
  state: SidePanelState,
  miniMap: MiniMapModel,
  messages: MessageLog,
  evaluation: ShownEvaluation?,
  board: NotificationBoard,
  theme: () -> InterfaceTheme,
) {
  val view by rememberModelState(state, read = { it.view() }, attach = ::listenTo)
  val shown by rememberModelState(board, read = { it.isShown }, attach = ::listenTo)
  LaunchedEffect(shown) { state.showNotification(shown) }
  BoxWithConstraints(Modifier.fillMaxSize()) {
    val available = maxHeight.value.roundToInt()
    Column(Modifier.fillMaxSize()) {
      MiniMapPart(state, view, miniMap)
      HorizontalDivider()
      Heading(guiText("side.messages"))
      MessagesPart(state, view, available, messages, board, theme)
      if (!view.evaluationFolded) {
        Divider(state, available)
      }
      EvaluationPart(state, view, evaluation)
    }
  }
}

@Composable
private fun MiniMapPart(state: SidePanelState, view: SidePanelView, miniMap: MiniMapModel) {
  FoldBar("side.mini_map", view.miniMapFolded, partAbove = true, onClick = state::toggleMiniMap)
  if (!view.miniMapFolded) {
    MiniMapScreen(miniMap)
  }
}

@Composable
private fun ColumnScope.MessagesPart(
  state: SidePanelState,
  view: SidePanelView,
  available: Int,
  messages: MessageLog,
  board: NotificationBoard,
  theme: () -> InterfaceTheme,
) {
  // the messages keep what the evaluation leaves while it is folded away
  val size =
    if (view.evaluationFolded) {
      Modifier.weight(1f)
    } else {
      Modifier.height(state.messagesHeight(available).dp)
    }
  Box(size.fillMaxWidth().padding(horizontal = MicropolisTheme.spacing.s)) {
    if (view.notificationShown) {
      NotificationScreen(board, theme)
    } else {
      MessagesScreen(messages, theme)
    }
  }
}

@Composable
private fun ColumnScope.EvaluationPart(
  state: SidePanelState,
  view: SidePanelView,
  evaluation: ShownEvaluation?,
) {
  HorizontalDivider()
  FoldBar(
    "side.evaluation",
    view.evaluationFolded,
    partAbove = false,
    onClick = state::toggleEvaluation,
    showName = true,
  )
  if (!view.evaluationFolded) {
    Box(
      Modifier.weight(1f)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = MicropolisTheme.spacing.s)
    ) {
      evaluation?.let { EvaluationScreen(it.model, it.events) }
    }
  }
}

@Composable
private fun Heading(text: String) {
  Text(
    text,
    Modifier.padding(MicropolisTheme.spacing.s),
    style = MicropolisTheme.type.section,
  )
}

/**
 * The bar that folds a part: its arrow points where the part goes when it folds, and the whole bar
 * is the button, named after the part for screen readers.
 */
@Composable
private fun FoldBar(
  key: String,
  folded: Boolean,
  partAbove: Boolean,
  onClick: () -> Unit,
  showName: Boolean = false,
) {
  val name = guiText(key)
  // the arrow shows where the part goes: up for a part above that folds, down for one below
  val arrow = if (folded == partAbove) "▾" else "▴"
  Row(
    Modifier.fillMaxWidth()
      .height(MicropolisTheme.sizes.target)
      .testTag("fold.$key")
      .focusRing()
      .semantics {
        role = Role.Button
        contentDescription = name
      }
      .clickable(onClickLabel = guiText("fold.tip"), onClick = onClick)
      .padding(horizontal = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(if (showName) name else "", style = MicropolisTheme.type.section)
    Text(arrow)
  }
}

/** The divider below the messages: drag it or press the arrow keys while it has the focus. */
@Composable
private fun Divider(state: SidePanelState, available: Int) {
  val density = LocalDensity.current
  var focused by remember { mutableStateOf(false) }
  val description = guiText("side.divider")
  val color =
    if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
  Box(
    Modifier.fillMaxWidth()
      .height(MicropolisTheme.sizes.target)
      .testTag("divider.side")
      .semantics { contentDescription = description }
      .onFocusChanged { focused = it.isFocused }
      .onKeyEvent { event -> moveWithKeys(event, state, available) }
      .focusable()
      .pointerInput(available) {
        detectVerticalDragGestures { _, delta ->
          state.moveDivider(with(density) { delta.toDp().value.roundToInt() }, available)
        }
      }
      .padding(vertical = (MicropolisTheme.sizes.target - DIVIDER_HEIGHT) / 2)
      .background(color)
  )
}

private fun moveWithKeys(
  event: androidx.compose.ui.input.key.KeyEvent,
  state: SidePanelState,
  available: Int,
): Boolean {
  if (event.type != KeyEventType.KeyDown) {
    return false
  }
  val step =
    when (event.key) {
      Key.DirectionUp -> -KEY_STEP
      Key.DirectionDown -> KEY_STEP
      else -> return false
    }
  state.moveDivider(step, available)
  return true
}

private fun listenTo(state: SidePanelState, changed: () -> Unit): () -> Unit {
  val detach = state.subscribe { changed() }
  return { detach.run() }
}

private fun listenTo(board: NotificationBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
