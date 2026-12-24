package micropolisj.presentation.compose.sound

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType

/** The press of [key], made without a window. */
@OptIn(InternalComposeUiApi::class)
internal fun menuKey(key: Key): KeyEvent = KeyEvent(key, KeyEventType.KeyDown)
