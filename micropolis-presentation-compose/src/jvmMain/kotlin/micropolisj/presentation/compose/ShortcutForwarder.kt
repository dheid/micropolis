package micropolisj.presentation.compose

import androidx.compose.ui.awt.ComposePanel
import java.awt.Component
import java.awt.KeyEventPostProcessor
import java.awt.KeyboardFocusManager
import java.awt.event.HierarchyEvent
import java.awt.event.KeyEvent
import javax.swing.SwingUtilities

/**
 * Passes the shortcuts that a composable did not use on to the Swing key bindings of the window.
 * The focus owner of a [ComposePanel] is a canvas of the Skia layer, and Swing's menu accelerators
 * and input maps of the root pane do not see the keys of such a component. Plain keys stay with the
 * composable, unless [plainKeys] passes them on too, for a panel whose window binds plain keys;
 * tool keys are not affected, because `ToolKeys` is a `KeyEventDispatcher`.
 */
internal class ShortcutForwarder(
  private val panel: Component,
  private val plainKeys: Boolean = false,
  private val process: (KeyEvent) -> Boolean,
) : KeyEventPostProcessor {

  override fun postProcessKeyEvent(event: KeyEvent): Boolean {
    if (isShortcut(event) && !event.isConsumed && isInsidePanel(event)) {
      process(event)
    }
    return false
  }

  private fun isInsidePanel(event: KeyEvent): Boolean {
    val source = event.source
    return source is Component && SwingUtilities.isDescendingFrom(source, panel)
  }

  private fun isShortcut(event: KeyEvent): Boolean =
    event.id == KeyEvent.KEY_PRESSED &&
      (plainKeys ||
        event.isControlDown ||
        event.isAltDown ||
        event.isMetaDown ||
        event.keyCode in KeyEvent.VK_F1..KeyEvent.VK_F12)
}

/**
 * Lets the shortcuts of the window work while the [panel] has the focus: registers a
 * [ShortcutForwarder] for as long as the panel is displayable.
 */
public fun forwardShortcuts(panel: ComposePanel) {
  register(panel, ShortcutForwarder(panel, process = SwingUtilities::processKeyBindings))
}

/**
 * Lets every key that a composable of the [panel] did not use reach the key bindings of the window,
 * plain keys too, such as zooming with Plus and Minus while the map has the focus.
 */
public fun forwardKeys(panel: ComposePanel) {
  register(panel, ShortcutForwarder(panel, plainKeys = true, SwingUtilities::processKeyBindings))
}

private fun register(panel: ComposePanel, forwarder: ShortcutForwarder) {
  val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()
  panel.addHierarchyListener { event ->
    if (event.changeFlags and HierarchyEvent.DISPLAYABILITY_CHANGED.toLong() != 0L) {
      if (panel.isDisplayable) {
        focusManager.addKeyEventPostProcessor(forwarder)
      } else {
        focusManager.removeKeyEventPostProcessor(forwarder)
      }
    }
  }
}
