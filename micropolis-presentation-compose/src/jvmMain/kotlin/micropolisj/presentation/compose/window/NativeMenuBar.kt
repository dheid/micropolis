package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.MenuScope
import java.awt.Desktop
import java.awt.EventQueue
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.ApplicationMenu
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MainMenu
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuEntry
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import micropolisj.presentation.client.menu.MenuSeparator
import micropolisj.presentation.compose.composeKey
import micropolisj.presentation.compose.sound.clicking

/**
 * The menus of [menu] in the menu bar of macOS at the top of the screen, as every Mac program shows
 * them: about, settings and quit in the application menu, the others without mnemonics, which macOS
 * has none of. It needs the system property `apple.laf.useScreenMenuBar`, set before the window.
 */
@Composable
internal fun FrameWindowScope.NativeMenuBar(menu: MainMenu) {
  val groups by rememberMenus(menu)
  ApplicationMenuCommands(groups)
  MenuBar {
    ApplicationMenu.gameMenus(groups).forEach { group ->
      Menu(group.label) { NativeEntries(group.entries) }
    }
  }
}

/** Runs the commands of [menus] that the application menu of macOS offers. */
@Composable
private fun ApplicationMenuCommands(menus: List<MenuGroup>) {
  val current by rememberUpdatedState(menus)
  DisposableEffect(Unit) {
    val desktop = Desktop.getDesktop()
    // the system calls the handlers on its own thread, the game changes its city on the event
    // thread
    val run = { role: MenuRole ->
      EventQueue.invokeLater {
        ApplicationMenu.commandFor(current, role).ifPresent { it.action.run() }
      }
    }
    desktop.setAboutHandler { run(MenuRole.ABOUT) }
    desktop.setPreferencesHandler { run(MenuRole.SETTINGS) }
    desktop.setQuitHandler { _, response ->
      // the game asks about unsaved changes and closes the window itself
      response.cancelQuit()
      run(MenuRole.QUIT)
    }
    onDispose {
      desktop.setAboutHandler(null)
      desktop.setPreferencesHandler(null)
      desktop.setQuitHandler(null)
    }
  }
}

@Composable
private fun MenuScope.NativeEntries(entries: List<MenuEntry>) {
  entries.forEach { entry ->
    when (entry) {
      is MenuSeparator -> Separator()
      is MenuGroup -> Menu(entry.label) { NativeEntries(entry.entries) }
      is MenuCommand -> NativeCommand(entry)
    }
  }
}

@Composable
private fun MenuScope.NativeCommand(command: MenuCommand) {
  val shortcut = command.shortcut?.let(::nativeShortcut)
  val run = clicking { command.action.run() }
  when (command.kind) {
    CommandKind.PLAIN ->
      Item(command.label, enabled = command.enabled, shortcut = shortcut, onClick = run)
    CommandKind.CHECK ->
      CheckboxItem(
        command.label,
        command.selected,
        enabled = command.enabled,
        shortcut = shortcut,
      ) {
        run()
      }
    CommandKind.RADIO ->
      RadioButtonItem(
        command.label,
        command.selected,
        enabled = command.enabled,
        shortcut = shortcut,
      ) {
        run()
      }
  }
}

/**
 * The shortcut of the macOS menu bar for [shortcut], which takes the Command key where other
 * systems take Ctrl; `null` for a shortcut without Ctrl, which the window keeps, so that it does
 * not run twice, or for a key that the system does not know.
 */
internal fun nativeShortcut(shortcut: Shortcut): KeyShortcut? {
  val key = composeKey(shortcut.key) ?: return null
  return if (shortcut.control) {
    KeyShortcut(key, meta = true, shift = shortcut.shift, alt = shortcut.alt)
  } else {
    null
  }
}
