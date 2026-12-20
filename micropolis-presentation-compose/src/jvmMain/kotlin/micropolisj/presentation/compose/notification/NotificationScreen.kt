package micropolisj.presentation.compose.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import java.util.Locale
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.Notice
import micropolisj.presentation.client.notification.NoticeKind
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.NotificationView
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

private const val OPAQUE = 0xFF000000.toInt()
private const val FOREGROUND = "Micropolis.notification.foreground"

/**
 * The notification pane of [board] in the colors of the [theme] at the time: nothing while no
 * notification is open, otherwise the [NotificationContent] of the open one, with the excerpt of
 * the map around its place. It follows the board while it is in the composition, and lets go of the
 * city when the board shows another.
 */
@Composable
public fun NotificationScreen(
  board: NotificationBoard,
  shower: PlaceShower,
  compact: Boolean = false,
  theme: () -> InterfaceTheme,
) {
  val view: NotificationView? by
    rememberModelState(
      board,
      read = { it.view },
      attach = ::listenTo,
    )
  val open = view ?: return
  val notice = open.notice()
  // read again whenever the notification changes, so that a new theme shows with the next one
  val current = theme()
  val colors = remember(current, notice.kind()) { headingColors(current, notice.kind()) }
  val place = notice.location()
  MicropolisTheme(current) {
    NotificationContent(
      title = notice.title(),
      detail = notice.detail(),
      rows = emptyList(),
      dismiss = guiText("notification.dismiss"),
      colors = colors,
      onDismiss = board::dismiss,
      excerpt = place?.let { { MapExcerpt(open.city(), it) } },
      action = actionOf(board, shower, notice),
      compact = compact,
    )
  }
}

/** Opens the page a notice offers, or else shows the player what the notice is about. */
@Composable
private fun actionOf(
  board: NotificationBoard,
  shower: PlaceShower,
  notice: Notice,
): NotificationAction? {
  if (notice.link().isNotEmpty()) {
    return NotificationAction(guiText("update.open"), board::openLink)
  }
  if (!PlaceShower.canShow(board.openMessage, notice.location())) {
    return null
  }
  return NotificationAction(guiText("notification.show")) {
    shower.show(board.openMessage, notice.location())
  }
}

private fun headingColors(theme: InterfaceTheme, kind: NoticeKind): NotificationColors {
  val palette = InterfaceColors.forTheme(theme)
  val background =
    palette.getValue("Micropolis.notification.${kind.name.lowercase(Locale.ROOT)}.background")
  return NotificationColors(
    heading = Color(OPAQUE or background),
    onHeading = Color(OPAQUE or palette.getValue(FOREGROUND)),
  )
}

private fun listenTo(board: NotificationBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
