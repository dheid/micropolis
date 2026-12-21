package micropolisj.presentation.compose.map

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerButton as ComposeButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import java.awt.event.MouseWheelEvent
import java.util.EnumSet
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.PointerAt
import micropolisj.presentation.client.map.PointerButton
import micropolisj.presentation.client.map.WheelTurn

/**
 * Hands the mouse and the wheel over the map to [input]; positions are in pixels of the map, a
 * pixel of the screen [pixelScale] large. A press first gives the map the focus by [focus], because
 * the keys act on the map only while it has it.
 */
internal fun Modifier.mapPointer(
  state: CityMapState,
  input: MapInput,
  pixelScale: Float,
  focus: () -> Unit,
): Modifier =
  pointerInput(input, pixelScale) {
    awaitPointerEventScope {
      while (true) {
        val event = awaitPointerEvent()
        input.guard.accept { handle(event, state, input, pixelScale, focus) }
        event.changes.forEach { it.consume() }
      }
    }
  }

// the button of a press or release is experimental on the desktop, but no other API names it
@OptIn(ExperimentalComposeUiApi::class)
private fun handle(
  event: PointerEvent,
  state: CityMapState,
  input: MapInput,
  pixelScale: Float,
  focus: () -> Unit,
) {
  val change = event.changes.firstOrNull() ?: return
  // in photo mode the map only zooms and scrolls: no tool, no cursor, no menu
  if (state.framing && event.type != PointerEventType.Scroll) return
  val at =
    PointerAt(
      (change.position.x / pixelScale).toInt(),
      (change.position.y / pixelScale).toInt(),
      event.keyboardModifiers.isCtrlPressed,
      event.keyboardModifiers.isShiftPressed,
    )
  when (event.type) {
    PointerEventType.Press -> {
      focus()
      buttonOf(event.button)?.let { input.pointer.press(it, at) }
    }
    PointerEventType.Release -> buttonOf(event.button)?.let { input.pointer.release(it, at) }
    PointerEventType.Move -> {
      val held = heldButtons(event)
      if (held.isEmpty()) input.pointer.move(at) else input.pointer.drag(held, at)
    }
    PointerEventType.Enter -> state.isPointerInside = true
    PointerEventType.Exit -> {
      state.isPointerInside = false
      input.pointer.exit()
    }
    PointerEventType.Scroll -> input.wheel.turn(wheelTurn(event, at))
  }
}

private fun buttonOf(button: ComposeButton?): PointerButton? =
  when (button) {
    ComposeButton.Primary -> PointerButton.PRIMARY
    ComposeButton.Tertiary -> PointerButton.MIDDLE
    ComposeButton.Secondary -> PointerButton.SECONDARY
    else -> null
  }

private fun heldButtons(event: PointerEvent): EnumSet<PointerButton> {
  val held = EnumSet.noneOf(PointerButton::class.java)
  if (event.buttons.isPrimaryPressed) held.add(PointerButton.PRIMARY)
  if (event.buttons.isTertiaryPressed) held.add(PointerButton.MIDDLE)
  if (event.buttons.isSecondaryPressed) held.add(PointerButton.SECONDARY)
  return held
}

// the AWT event tells the precise rotation and the keys as the Swing map saw them
private fun wheelTurn(event: PointerEvent, at: PointerAt): WheelTurn {
  val wheel = event.nativeEvent as? MouseWheelEvent
  if (wheel != null) {
    return WheelTurn(
      wheel.preciseWheelRotation,
      wheel.isShiftDown,
      wheel.isControlDown,
      wheel.`when`,
      at.x,
      at.y,
    )
  }
  val delta = event.changes.first().scrollDelta
  val sideways = delta.y == 0f && delta.x != 0f
  return WheelTurn(
    (if (sideways) delta.x else delta.y).toDouble(),
    sideways || event.keyboardModifiers.isShiftPressed,
    event.keyboardModifiers.isCtrlPressed,
    event.changes.first().uptimeMillis,
    at.x,
    at.y,
  )
}
