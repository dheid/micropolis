package micropolisj.presentation.compose.window

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MainMenu
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuEntry
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuSeparator
import micropolisj.presentation.client.menu.MenuShortcuts
import micropolisj.presentation.compose.keyName
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.shortcutText

/** Which menu of the bar is open, so that the keys can open one. */
internal class MenuBarState {
  /** The position of the open menu in the bar, or `null` while all are closed. */
  var opened: Int? by mutableStateOf(null)
}

/**
 * The menu bar at the top of the window, drawn with the menus of Material 3 and again whenever
 * [menu] changes; [state] says which menu is open.
 */
@Composable
internal fun GameMenuBar(menu: MainMenu, state: MenuBarState) {
  val groups by
    rememberModelState(
      menu,
      read = { it.menus() },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        stop::run
      },
    )
  MenuBarContent(groups, state)
}

/** The bar of the [menus], each opening below its title. */
@Composable
internal fun MenuBarContent(menus: List<MenuGroup>, state: MenuBarState) {
  Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
    menus.forEachIndexed { index, group ->
      Box {
        TextButton(onClick = { state.opened = index }) { Text(group.label) }
        DropdownMenu(
          expanded = state.opened == index,
          onDismissRequest = { state.opened = null },
          modifier = Modifier.closedByEscape { state.opened = null },
        ) {
          Entries(group.entries) { state.opened = null }
        }
      }
    }
  }
}

/**
 * Closes a menu by Escape before a focused item sees it, which otherwise only gives up its focus
 * and leaves the menu open.
 */
private fun Modifier.closedByEscape(close: () -> Unit): Modifier = onPreviewKeyEvent { event ->
  val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
  if (escape) close()
  escape
}

/**
 * Runs the command of a shortcut, or opens a menu by Alt and its mnemonic, or the first by F10, as
 * menu bars do; whether it used the key. Keys with the Meta key held down belong to the system.
 */
internal fun MenuBarState.handle(event: KeyEvent, menus: List<MenuGroup>): Boolean {
  if (event.type != KeyEventType.KeyDown || event.isMetaPressed) {
    return false
  }
  val name = keyName(event.key) ?: return false
  val shortcut = Shortcut(name, event.isCtrlPressed, event.isShiftPressed, event.isAltPressed)
  val command = MenuShortcuts.commandFor(menus, shortcut)
  if (command.isPresent) {
    command.get().action.run()
    return true
  }
  val menu =
    when {
      event.key == Key.F10 && shortcut.isPlain -> 0
      event.isAltPressed && !event.isCtrlPressed && !event.isShiftPressed ->
        menus.indexOfFirst { it.mnemonic?.uppercaseChar()?.toString() == name }
      else -> -1
    }
  if (menu < 0 || menus.isEmpty()) {
    return false
  }
  opened = menu
  return true
}

@Composable
private fun Entries(entries: List<MenuEntry>, close: () -> Unit) {
  entries.forEach { entry ->
    when (entry) {
      is MenuSeparator -> HorizontalDivider()
      is MenuGroup -> Submenu(entry, close)
      is MenuCommand -> Command(entry, close)
    }
  }
}

@Composable
private fun Submenu(group: MenuGroup, close: () -> Unit) {
  var open by remember { mutableStateOf(false) }
  Box {
    DropdownMenuItem(
      text = { Text(group.label) },
      onClick = { open = true },
      trailingIcon = { Text(SUBMENU_MARK) },
    )
    DropdownMenu(
      expanded = open,
      onDismissRequest = { open = false },
      modifier = Modifier.closedByEscape { open = false },
    ) {
      Entries(group.entries) {
        open = false
        close()
      }
    }
  }
}

@Composable
private fun Command(command: MenuCommand, close: () -> Unit) {
  val shortcut = command.shortcut?.let { shortcutText(it) }
  DropdownMenuItem(
    text = { Text(command.label) },
    onClick = {
      close()
      command.action.run()
    },
    enabled = command.enabled,
    leadingIcon =
      when (command.kind) {
        CommandKind.PLAIN -> null
        CommandKind.CHECK -> ({ Checkbox(command.selected, onCheckedChange = null) })
        CommandKind.RADIO -> ({ RadioButton(command.selected, onClick = null) })
      },
    trailingIcon = shortcut?.let { text -> { Text(text) } },
  )
}

/** Marks an item that opens a submenu, as menus of the desktop do. */
private const val SUBMENU_MARK = "▸"
