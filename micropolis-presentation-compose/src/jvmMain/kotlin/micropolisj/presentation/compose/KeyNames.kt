package micropolisj.presentation.compose

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent as ComposeKeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import java.awt.event.InputEvent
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

/**
 * The text of [shortcut] as the system names its keys, such as Ctrl+S, or `null` where its key is
 * unknown.
 */
internal fun shortcutText(shortcut: Shortcut): String? =
  CODES[shortcut.key]?.let { code ->
    val modifiers =
      (if (shortcut.control) InputEvent.CTRL_DOWN_MASK else 0) or
        (if (shortcut.shift) InputEvent.SHIFT_DOWN_MASK else 0) or
        (if (shortcut.alt) InputEvent.ALT_DOWN_MASK else 0)
    val keyText = KeyEvent.getKeyText(code)
    if (modifiers == 0) keyText else InputEvent.getModifiersExText(modifiers) + "+" + keyText
  }

/** Whether [event] presses the key of this shortcut with exactly its modifiers. */
internal fun Shortcut.matches(event: ComposeKeyEvent): Boolean =
  event.key == composeKey(key) &&
    event.isCtrlPressed == control &&
    event.isShiftPressed == shift &&
    event.isAltPressed == alt &&
    !event.isMetaPressed
