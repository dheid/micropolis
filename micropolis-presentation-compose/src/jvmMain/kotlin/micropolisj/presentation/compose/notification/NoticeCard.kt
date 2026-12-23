package micropolisj.presentation.compose.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.ThemeValues
import micropolisj.presentation.compose.focus.KeyboardFocusIndication
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.DEFAULT_SPACING

private val CARD_WIDTH = 400.dp
private val CARD_MAX_HEIGHT = 720.dp

// with less than this beside the card of the tutorial, the preview would push the words out of
// sight
private val PREVIEW_ROOM = 376.dp
private val CARD_SHAPE = RoundedCornerShape(12.dp)
private val CARD_ELEVATION = 6.dp

/** Whether the card of the tutorial lies on the map as well as the notice. */
internal val LocalNoticeBesideCard = compositionLocalOf { false }

/**
 * The open notice of [board] as a card in the top right corner of the box it is in, which only
 * takes the input on the card itself. It stays until the player closes it and is announced to
 * screen readers; [onClosed] runs when it goes, so that the focus can return to the map.
 */
@Composable
public fun NoticeCard(
  board: NotificationBoard,
  shower: PlaceShower,
  theme: () -> InterfaceTheme,
  graphics: GraphicsSet,
  modifier: Modifier = Modifier,
  onClosed: () -> Unit = {},
) {
  val shown: Boolean by rememberModelState(board, read = { it.isShown }, attach = ::follow)
  if (!shown) {
    return
  }
  val closed by rememberUpdatedState(onClosed)
  DisposableEffect(Unit) { onDispose { closed() } }
  val shared = LocalNoticeBesideCard.current
  // no theme surface here, which would fill the rounded corners of the card
  BoxWithConstraints(modifier.fillMaxSize(), Alignment.TopEnd) {
    // the words come before the preview of the map where the tutorial leaves little room
    val preview = !shared || maxHeight >= PREVIEW_ROOM
    Box(Modifier.padding(DEFAULT_SPACING.s)) {
      ThemeValues(theme()) {
        Surface(
          Modifier.width(CARD_WIDTH)
            .heightIn(max = CARD_MAX_HEIGHT)
            .testTag("notice.card")
            .semantics { liveRegion = LiveRegionMode.Polite },
          shape = CARD_SHAPE,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          shadowElevation = CARD_ELEVATION,
        ) {
          KeyboardFocusIndication {
            CompositionLocalProvider(LocalNoticePreview provides preview) {
              NotificationScreen(board, shower, graphics, compact = true, theme = theme)
            }
          }
        }
      }
    }
  }
}

private fun follow(board: NotificationBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
