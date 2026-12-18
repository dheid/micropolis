package micropolisj.presentation.compose.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.MenuBarScope
import androidx.compose.ui.window.MenuScope
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MainMenu
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuEntry
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuSeparator
import micropolisj.presentation.compose.rememberModelState

/**
 * The menu bar of the window, drawn again whenever [menu] changes. On macOS Compose puts it into
 * the system menu bar, elsewhere it is the menu bar of the window.
 */
@Composable
internal fun FrameWindowScope.GameMenuBar(menu: MainMenu) {
  val groups by
    rememberModelState(
      menu,
      read = { it.menus() },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        stop::run
      },
    )
  MenuBar { groups.forEach { Group(it) } }
}

@Composable
private fun MenuBarScope.Group(group: MenuGroup) {
  Menu(group.label, group.mnemonic) { Entries(group.entries) }
}

@Composable
private fun MenuScope.Entries(entries: List<MenuEntry>) {
  entries.forEach { entry ->
    when (entry) {
      is MenuSeparator -> Separator()
      is MenuGroup -> Menu(entry.label, mnemonic = entry.mnemonic) { Entries(entry.entries) }
      is MenuCommand -> Command(entry)
    }
  }
}

@Composable
private fun MenuScope.Command(command: MenuCommand) {
  val shortcut = menuShortcut(command.shortcut)
  when (command.kind) {
    CommandKind.PLAIN ->
      Item(
        command.label,
        enabled = command.enabled,
        mnemonic = command.mnemonic,
        shortcut = shortcut,
        onClick = { command.action.run() },
      )
    CommandKind.CHECK ->
      CheckboxItem(
        command.label,
        checked = command.selected,
        enabled = command.enabled,
        mnemonic = command.mnemonic,
        shortcut = shortcut,
        onCheckedChange = { command.action.run() },
      )
    CommandKind.RADIO ->
      RadioButtonItem(
        command.label,
        selected = command.selected,
        enabled = command.enabled,
        mnemonic = command.mnemonic,
        shortcut = shortcut,
        onClick = { command.action.run() },
      )
  }
}
