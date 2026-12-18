package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.input.key.nativeKeyCode
import java.awt.event.KeyEvent
import micropolisj.presentation.client.keys.Shortcut

private const val KEY_CONSTANT_PREFIX = "VK_"

// The key names of the resource bundle are those of the AWT key constants without VK_, and a
// Compose key on the desktop carries the AWT key code, so the constants name both.
private val CODES: Map<String, Int> =
  KeyEvent::class
    .java
    .fields
    .filter { it.name.startsWith(KEY_CONSTANT_PREFIX) && it.type == Int::class.javaPrimitiveType }
    .associate { it.name.removePrefix(KEY_CONSTANT_PREFIX) to it.getInt(null) }

private val NAMES: Map<Int, String> =
  CODES.entries.groupBy({ it.value }, { it.key }).mapValues {
    it.value.first()
  }

/** The Compose key that the bundle names, or `null` for a name that AWT does not know. */
internal fun composeKey(name: String): Key? = CODES[name]?.let { Key(it) }

/** The name of the key in the resource bundle, or `null` for a key that has none. */
internal fun keyName(key: Key): String? = NAMES[key.nativeKeyCode]

/** The menu shortcut of [shortcut], or `null` where its key is unknown. */
internal fun menuShortcut(shortcut: Shortcut?): KeyShortcut? = shortcut?.let {
  composeKey(it.key)?.let { key ->
    KeyShortcut(key, ctrl = it.control, shift = it.shift, alt = it.alt)
  }
}
