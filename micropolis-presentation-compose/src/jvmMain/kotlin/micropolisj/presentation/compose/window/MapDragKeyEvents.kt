package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import micropolisj.presentation.client.keys.MapDragKey

/**
 * Hands a key event of the window to the Space key that drags the map, before the focused control
 * sees it; whether the map took it.
 */
internal fun MapDragKey.handle(event: KeyEvent): Boolean =
  when {
    event.key == Key.Spacebar && event.type == KeyEventType.KeyDown -> pressed()
    event.key == Key.Spacebar && event.type == KeyEventType.KeyUp -> released()
    event.type == KeyEventType.Unknown -> typed(event.utf16CodePoint.toChar())
    else -> false
  }
