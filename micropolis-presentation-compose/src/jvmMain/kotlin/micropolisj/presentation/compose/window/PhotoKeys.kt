package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import micropolisj.presentation.client.photo.PhotoMode

/** Leaves photo mode on the Escape key; whether the key was used. */
internal fun PhotoMode.handle(event: KeyEvent): Boolean =
  event.type == KeyEventType.KeyDown && event.key == Key.Escape && escape()
