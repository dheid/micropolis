package micropolisj.presentation.compose.notification

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.DEFAULT_SPACING

private val CARD_WIDTH = 280.dp
private val CARD_MAX_HEIGHT = 440.dp
private val CARD_SHAPE = RoundedCornerShape(10.dp)
private val CARD_ELEVATION = 6.dp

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
  modifier: Modifier = Modifier,
  onClosed: () -> Unit = {},
) {
  val shown: Boolean by rememberModelState(board, read = { it.isShown }, attach = ::follow)
  if (!shown) {
    return
  }
  val closed by rememberUpdatedState(onClosed)
  DisposableEffect(Unit) { onDispose { closed() } }
  // the theme paints its own background, so it must be no larger than the card
  Box(modifier.fillMaxSize(), Alignment.TopEnd) {
    Box(Modifier.padding(DEFAULT_SPACING.s)) {
      MicropolisTheme(theme()) {
        Surface(
          Modifier.width(CARD_WIDTH)
            .heightIn(max = CARD_MAX_HEIGHT)
            .testTag("notice.card")
            .semantics { liveRegion = LiveRegionMode.Polite },
          shape = CARD_SHAPE,
          shadowElevation = CARD_ELEVATION,
        ) {
          NotificationScreen(board, shower, compact = true, theme = theme)
        }
      }
    }
  }
}

private fun follow(board: NotificationBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
