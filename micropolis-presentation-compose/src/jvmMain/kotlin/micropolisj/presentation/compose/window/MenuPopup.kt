package micropolisj.presentation.compose.window

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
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
 * A menu as the menus of the desktop are: below its title or beside its item, without the margin
 * that Material keeps from the top of the window, which put the menus of the bar 16 dp below it.
 * The arrow keys move between the items.
 */
@Composable
internal fun MenuPopup(
  place: MenuPlace,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val padding = with(LocalDensity.current) { MENU_PADDING.roundToPx() }
  Popup(
    popupPositionProvider = MenuPositions(place, padding),
    onDismissRequest = onDismissRequest,
    properties = PopupProperties(focusable = true),
  ) {
    val focus = LocalFocusManager.current
    // the menu takes the keys at once, so that the arrows and Escape work before any item has focus
    val menuFocus = remember { FocusRequester() }
    LaunchedEffect(menuFocus) { menuFocus.requestFocus() }
    Surface(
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
}

/** Puts a menu at its [place], within the window. */
private class MenuPositions(private val place: MenuPlace, private val padding: Int) :
  PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val (x, y) =
      when (place) {
        MenuPlace.BELOW -> anchorBounds.left to anchorBounds.bottom
        MenuPlace.BESIDE -> {
          val right = anchorBounds.right
          val fits = right + popupContentSize.width <= windowSize.width
          (if (fits) right else anchorBounds.left - popupContentSize.width) to
            anchorBounds.top - padding
        }
      }
    return IntOffset(
      x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
      y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)),
    )
  }
}
