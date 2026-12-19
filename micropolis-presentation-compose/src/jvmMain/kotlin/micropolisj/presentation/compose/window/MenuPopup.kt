package micropolisj.presentation.compose.window

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import micropolisj.presentation.client.menu.MenuEntry
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room above and below the items of a menu, as Material's menus have
private val MENU_PADDING = 8.dp

// the shadow of a menu, as Material's menus have
private val MENU_SHADOW = 3.dp

/** Where a menu opens: right below its title in the bar, or beside the item of its submenu. */
internal enum class MenuPlace {
  BELOW,
  BESIDE,
}

/**
 * Where a menu of the overlay goes: below its title or beside its item, given by their [bounds].
 */
private class MenuAnchor(val bounds: IntRect, val place: MenuPlace) : ParentDataModifier {
  override fun Density.modifyParentData(parentData: Any?): Any = this@MenuAnchor
}

/** The origin of the window, where the overlay layer starts, because it covers the whole window. */
private object WindowOrigin : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset = IntOffset.Zero
}

/**
 * The layer that holds all open menus of the bar, the menu below its title and the submenus beside
 * their items. It is one layer as large as the window, instead of a popup per menu, because a
 * focusable popup keeps the pointer from the content below it, so that neither the title of another
 * menu nor the item of the menu below a submenu could be hovered while it is open. The pointer
 * moving over a title opens its menu and a press outside the menus closes them.
 */
@Composable
internal fun MenuOverlay(menus: List<MenuGroup>, state: MenuBarState) {
  val opened = state.opened ?: return
  val group = menus.getOrNull(opened) ?: return
  val anchor = state.titleBounds[opened] ?: return
  Popup(
    popupPositionProvider = WindowOrigin,
    onDismissRequest = state::close,
    properties = PopupProperties(focusable = true, dismissOnClickOutside = false),
  ) {
    MenuLayer {
      // below the menus, so that a press on a menu never reaches it
      Box(Modifier.followsPointerOverTitles(state))
      MenuLevel(group.entries, depth = 0, anchor, MenuPlace.BELOW, state)
    }
  }
}

/** Opens the menu of the title under the pointer, and closes the menus by a press elsewhere. */
private fun Modifier.followsPointerOverTitles(state: MenuBarState): Modifier =
  pointerInput(state) {
    awaitPointerEventScope {
      while (true) {
        val event = awaitPointerEvent()
        val title = state.titleAt(event.changes.first().position)
        when (event.type) {
          PointerEventType.Move,
          PointerEventType.Enter -> if (title != null && title != state.opened) state.open(title)
          PointerEventType.Press -> if (title == null || title == state.opened) state.close()
          else -> Unit
        }
      }
    }
  }

/** One menu of the overlay and, beside the open item of it, the submenu of that item, and so on. */
@Composable
private fun MenuLevel(
  entries: List<MenuEntry>,
  depth: Int,
  anchor: IntRect,
  place: MenuPlace,
  state: MenuBarState,
) {
  val submenu = state.path.getOrNull(depth)?.let { entries.getOrNull(it) as? MenuGroup }
  val submenuAnchor = submenu?.let { state.itemBounds[state.path.take(depth + 1)] }
  MenuPopup(
    MenuAnchor(anchor, place),
    hasSubmenu = submenuAnchor != null,
    modifier =
      Modifier.closedByEscape { state.closeFrom(depth) }
        .opensBy(Key.DirectionLeft) { if (depth > 0) state.closeFrom(depth) },
  ) {
    Entries(entries, depth, state)
  }
  if (submenu != null && submenuAnchor != null) {
    MenuLevel(submenu.entries, depth + 1, submenuAnchor, MenuPlace.BESIDE, state)
  }
}

/**
 * Puts the menus at the places of their [MenuAnchor], within the window, and what has none, the
 * pointer detection below the menus, over the whole window.
 */
@Composable
private fun MenuLayer(content: @Composable () -> Unit) {
  val padding = with(LocalDensity.current) { MENU_PADDING.roundToPx() }
  Layout(content, Modifier.fillMaxSize()) { measurables, constraints ->
    val window = IntSize(constraints.maxWidth, constraints.maxHeight)
    layout(window.width, window.height) {
      measurables.forEach { measurable ->
        val anchor = measurable.parentData as? MenuAnchor
        if (anchor == null) {
          measurable.measure(Constraints.fixed(window.width, window.height)).place(0, 0)
        } else {
          val menu = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
          val at = menuPosition(anchor, IntSize(menu.width, menu.height), window, padding)
          menu.place(at.x, at.y)
        }
      }
    }
  }
}

/**
 * A menu as the menus of the desktop are, without the margin that Material keeps from the top of
 * the window, which put the menus of the bar 16 dp below it. The arrow keys move between the items,
 * and the menu takes the keys when it opens and again when its submenu closes, so that the arrows
 * and Escape work before any item has focus.
 */
@Composable
private fun MenuPopup(
  anchor: MenuAnchor,
  hasSubmenu: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val focus = LocalFocusManager.current
  val menuFocus = remember { FocusRequester() }
  LaunchedEffect(hasSubmenu) { if (!hasSubmenu) menuFocus.requestFocus() }
  Surface(
    Modifier.then(anchor),
    shape = MicropolisTheme.shapes.surface,
    color = MaterialTheme.colorScheme.surfaceContainer,
    shadowElevation = MENU_SHADOW,
  ) {
    Column(
      modifier
        .onPreviewKeyEvent { event ->
          val direction =
            when (event.key) {
              Key.DirectionDown -> FocusDirection.Next
              Key.DirectionUp -> FocusDirection.Previous
              else -> null
            }
          if (direction != null && event.type == KeyEventType.KeyDown) {
            focus.moveFocus(direction)
          }
          direction != null
        }
        .focusRequester(menuFocus)
        .focusable()
        .width(IntrinsicSize.Max)
        .verticalScroll(rememberScrollState())
        .padding(vertical = MENU_PADDING),
      content = content,
    )
  }
}

/** Where a menu goes: at its anchor, flipped to the other side of it or moved to fit the window. */
private fun menuPosition(
  anchor: MenuAnchor,
  size: IntSize,
  window: IntSize,
  padding: Int,
): IntOffset {
  val bounds = anchor.bounds
  val (x, y) =
    when (anchor.place) {
      MenuPlace.BELOW -> bounds.left to bounds.bottom
      MenuPlace.BESIDE -> {
        val fits = bounds.right + size.width <= window.width
        (if (fits) bounds.right else bounds.left - size.width) to bounds.top - padding
      }
    }
  return IntOffset(
    x.coerceIn(0, (window.width - size.width).coerceAtLeast(0)),
    y.coerceIn(0, (window.height - size.height).coerceAtLeast(0)),
  )
}
