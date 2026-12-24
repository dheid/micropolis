package micropolisj.presentation.compose.window

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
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
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import kotlin.math.roundToInt
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MainMenu
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuEntry
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuSeparator
import micropolisj.presentation.client.menu.MenuShortcuts
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.keyName
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.shortcutText
import micropolisj.presentation.compose.sound.InterfaceAudio
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * Which menu of the bar is open, so that the keys can open one, and whether the mnemonic letters
 * are shown.
 */
internal class MenuBarState {
  /** The position of the open menu in the bar, or `null` while all are closed. */
  var opened: Int? by mutableStateOf(null)
    private set

  /** The position of the open submenu in each open menu, from the menu of the bar inwards. */
  var path: List<Int> by mutableStateOf(emptyList())
    private set

  /** Where the titles of the bar are in the window, so that the pointer over one can be told. */
  val titleBounds: MutableMap<Int, IntRect> = mutableStateMapOf()

  /** Where the items of open submenus are in the window, by their position in the menus. */
  val itemBounds: MutableMap<List<Int>, IntRect> = mutableStateMapOf()

  /** Whether the mnemonic letters of the menus are underlined, as while Alt is held. */
  var mnemonicsShown: Boolean by mutableStateOf(false)
    private set

  /**
   * Shows the mnemonics while Alt is held, as desktop menu bars do; Alt with Ctrl is AltGr on
   * Windows, which types characters instead.
   */
  fun track(event: KeyEvent) {
    mnemonicsShown = event.isAltPressed && !event.isCtrlPressed
  }

  /** Opens the menu at [index] of the bar, in place of the open one, with none of its submenus. */
  fun open(index: Int) {
    opened = index
    path = emptyList()
  }

  /** Closes all menus. */
  fun close() {
    opened = null
    path = emptyList()
  }

  /** Opens the submenu at [index] of the menu at [depth], and closes those of other items. */
  fun openSubmenu(depth: Int, index: Int) {
    path = path.take(depth) + index
  }

  /** Closes the submenu of the menu at [depth] and all below it, or the menu itself at depth 0. */
  fun closeFrom(depth: Int) {
    if (depth == 0) close() else path = path.take(depth - 1)
  }

  /** Closes the submenus of the menu at [depth], while the pointer is over another of its items. */
  fun closeSubmenus(depth: Int) {
    path = path.take(depth)
  }

  /** The position of the title at [point] of the window, or `null` where none is. */
  fun titleAt(point: Offset): Int? =
    titleBounds.entries
      .firstOrNull { it.value.contains(IntOffset(point.x.roundToInt(), point.y.roundToInt())) }
      ?.key

  /** Hides the mnemonics, when the window loses the keys and so never sees Alt released. */
  fun hideMnemonics() {
    mnemonicsShown = false
  }
}

/**
 * The menu bar at the top of the window, drawn flat on the window chrome in the text color, the
 * open title in the accent, with the menus of Material 3 and again whenever [menu] changes; [state]
 * says which menu is open.
 */
@Composable
internal fun GameMenuBar(menu: MainMenu, state: MenuBarState) {
  val groups by rememberMenus(menu)
  MenuBarContent(groups, state)
}

/** The menus of [menu] as they are now, again whenever they change. */
@Composable
internal fun rememberMenus(menu: MainMenu): State<List<MenuGroup>> =
  rememberModelState(
    menu,
    read = { it.menus() },
    attach = { model, changed ->
      val stop = model.subscribe(changed)
      stop::run
    },
  )

/** The bar of the [menus], each opening below its title. */
@Composable
internal fun MenuBarContent(menus: List<MenuGroup>, state: MenuBarState) {
  Box {
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer)) {
      menus.forEachIndexed { index, group ->
        MenuTitle(
          group,
          open = state.opened == index,
          state.mnemonicsShown,
          Modifier.onGloballyPositioned {
            state.titleBounds[index] = it.boundsInWindow().roundToIntRect()
          },
        ) {
          state.open(index)
        }
      }
    }
    MenuOverlay(menus, state)
  }
}

/**
 * The title of a menu in the bar: in the text color, filled while the pointer is over it and while
 * its menu is open, with a ring while it has the keyboard focus, and its mnemonic underlined while
 * [mnemonics] are shown. While a menu is open, the pointer over a title opens its menu instead
 * ([MenuOverlay]).
 */
@Composable
private fun MenuTitle(
  group: MenuGroup,
  open: Boolean,
  mnemonics: Boolean,
  modifier: Modifier,
  onOpen: () -> Unit,
) {
  val interactions = remember { MutableInteractionSource() }
  val hovered by interactions.collectIsHoveredAsState()
  val colors = MaterialTheme.colorScheme
  val fill =
    when {
      open -> colors.primary
      hovered -> colors.onSurface.copy(alpha = HOVER_ALPHA).compositeOver(colors.surfaceContainer)
      else -> Color.Transparent
    }
  Box(
    modifier
      .height(MicropolisTheme.sizes.control)
      .background(fill)
      .focusRing()
      .clickable(
        interactions,
        indication = null,
        role = Role.Button,
        onClick = clicking(onOpen),
      )
      .padding(horizontal = MicropolisTheme.spacing.s),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      mnemonicLabel(group.label, group.mnemonic.takeIf { mnemonics }),
      color = if (open) colors.onPrimary else colors.onSurface,
      style = MicropolisTheme.type.label,
    )
  }
}

/** The [label] with the first [mnemonic] letter in it underlined, of any case. */
private fun mnemonicLabel(label: String, mnemonic: Char?): AnnotatedString {
  val at = mnemonic?.let { label.indexOf(it, ignoreCase = true) } ?: -1
  return buildAnnotatedString {
    append(label)
    if (at >= 0) {
      addStyle(SpanStyle(textDecoration = TextDecoration.Underline), at, at + 1)
    }
  }
}

/**
 * Closes a menu by Escape before a focused item sees it, which otherwise only gives up its focus
 * and leaves the menu open.
 */
internal fun Modifier.closedByEscape(close: () -> Unit): Modifier = onPreviewKeyEvent { event ->
  val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
  if (escape) close()
  escape
}

/** Runs [action] on [key], as the arrows open and close submenus on the desktop. */
internal fun Modifier.opensBy(key: Key, action: () -> Unit): Modifier = onPreviewKeyEvent { event ->
  val pressed = event.type == KeyEventType.KeyDown && event.key == key
  if (pressed) action()
  pressed
}

/**
 * Runs the command of a shortcut, or opens a menu by Alt and its mnemonic, or the first by F10, as
 * menu bars do; whether it used the key. Keys with the Meta key held down belong to the system.
 */
internal fun MenuBarState.handle(
  event: KeyEvent,
  menus: List<MenuGroup>,
  audio: InterfaceAudio = InterfaceAudio.Silent,
): Boolean {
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
  // as a press on the title of the menu
  audio.click { open(menu) }
  return true
}

/**
 * The items of the menu at [depth] of the overlay; the pointer over an item opens or closes
 * submenus.
 */
@Composable
internal fun Entries(entries: List<MenuEntry>, depth: Int, state: MenuBarState) {
  entries.forEachIndexed { index, entry ->
    when (entry) {
      is MenuSeparator -> HorizontalDivider()
      is MenuGroup -> Submenu(entry, depth, index, state)
      is MenuCommand -> Command(entry, state) { state.closeSubmenus(depth) }
    }
  }
}

@Composable
private fun Submenu(group: MenuGroup, depth: Int, index: Int, state: MenuBarState) {
  val open = { state.openSubmenu(depth, index) }
  MenuItem(
    group.label,
    onClick = open,
    onHover = open,
    modifier =
      Modifier.onGloballyPositioned {
          state.itemBounds[state.path.take(depth) + index] = it.boundsInWindow().roundToIntRect()
        }
        .opensBy(Key.DirectionRight, open),
    trailingIcon = { Text(SUBMENU_MARK) },
  )
}

@Composable
private fun Command(command: MenuCommand, state: MenuBarState, onHover: () -> Unit) {
  val shortcut = command.shortcut?.let { shortcutText(it) }
  MenuItem(
    command.label,
    onClick = {
      state.close()
      command.action.run()
    },
    onHover = onHover,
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

/**
 * An item of a menu: one control high, as the items of desktop menus are, instead of the 48 dp rows
 * of touch screens (the item stays a target of more than 24 dp, WCAG 2.5.8), and as wide as its
 * text, because Material's items stop at 280 dp and clip the longer texts of some languages.
 */
@Composable
private fun MenuItem(
  label: String,
  onClick: () -> Unit,
  onHover: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
) {
  val interactions = remember { MutableInteractionSource() }
  val hovered by interactions.collectIsHoveredAsState()
  LaunchedEffect(hovered) { if (hovered) onHover() }
  val colors = MaterialTheme.colorScheme
  val content = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = DISABLED_ALPHA)
  Row(
    modifier
      .widthIn(min = ITEM_MIN_WIDTH)
      .clickable(
        interactions,
        LocalIndication.current,
        enabled = enabled,
        onClick = clicking(onClick),
      )
      .fillMaxWidth()
      .height(MicropolisTheme.sizes.control)
      .padding(horizontal = MicropolisTheme.spacing.m),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CompositionLocalProvider(LocalContentColor provides content) {
      leadingIcon?.invoke()
      Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, maxLines = 1)
      trailingIcon?.invoke()
    }
  }
}

// the narrowest item, as Material's menus have
private val ITEM_MIN_WIDTH = 112.dp

// the opacity of a disabled item of Material 3
private const val DISABLED_ALPHA = 0.38f

// the opacity of the hover layer of Material 3, because surfaceVariant is the surface itself here
private const val HOVER_ALPHA = 0.08f

/** Marks an item that opens a submenu, as menus of the desktop do. */
private const val SUBMENU_MARK = "▸"
