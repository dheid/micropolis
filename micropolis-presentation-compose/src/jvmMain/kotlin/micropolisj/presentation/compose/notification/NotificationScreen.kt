package micropolisj.presentation.compose.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import java.util.Locale
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.notification.MessageKind
import micropolisj.presentation.client.notification.Notice
import micropolisj.presentation.client.notification.NoticeKind
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.NotificationView
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.messages.KindShape
import micropolisj.presentation.compose.messages.kindName
import micropolisj.presentation.compose.rememberModelState

private const val OPAQUE = 0xFF000000.toInt()
private const val FOREGROUND = "Micropolis.notification.foreground"

/**
 * The notification pane of [board] in the colors of the [theme] at the time: nothing while no
 * notification is open, otherwise the [NotificationContent] of the open one, with the excerpt of
 * the map around its place, with the pictures of [graphics]. It follows the board while it is in
 * the composition, and lets go of the city when the board shows another.
 */
@Composable
public fun NotificationScreen(
  board: NotificationBoard,
  shower: PlaceShower,
  graphics: GraphicsSet,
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
  val place = notice.location()
  MicropolisTheme(current) {
    NotificationContent(
      title = notice.title(),
      text =
        NotificationText(
          notice.detail(),
          notice.lead(),
          guiText("notification.cause"),
          notice.cause(),
        ),
      kind = kindOf(current, notice.kind()),
      dismiss = guiText("notification.dismiss"),
      onDismiss = board::dismiss,
      excerpt =
        place?.let {
          {
            MapExcerpt(open.city(), it, graphics)
          }
        },
      action = actionOf(board, shower, notice),
      compact = compact,
    )
  }
}

/**
 * Shows the highscores or opens the page a notice offers, or else shows the player what the notice
 * is about.
 */
@Composable
private fun actionOf(
  board: NotificationBoard,
  shower: PlaceShower,
  notice: Notice,
): NotificationAction? {
  if (board.isOfferingHighscores) {
    return NotificationAction(guiText("highscore.show")) { board.buttonAction.run() }
  }
  if (notice.link().isNotEmpty()) {
    return NotificationAction(guiText("update.open")) { board.buttonAction.run() }
  }
  if (!PlaceShower.canShow(board.openMessage, notice.location())) {
    return null
  }
  return NotificationAction(guiText("messages.show_place")) {
    shower.show(board.openMessage, notice.location())
  }
}

@Composable
private fun kindOf(theme: InterfaceTheme, kind: NoticeKind): NotificationKind {
  val palette = InterfaceColors.forTheme(theme)
  val color =
    palette.getValue("Micropolis.notification.${kind.name.lowercase(Locale.ROOT)}.background")
  val message =
    when (kind) {
      NoticeKind.ALERT -> MessageKind.ALERT
      NoticeKind.DISASTER -> MessageKind.DISASTER
      NoticeKind.MILESTONE -> MessageKind.MILESTONE
      NoticeKind.INFO -> MessageKind.ADVICE
    }
  return NotificationKind(
    label = kindName(message),
    color = Color(OPAQUE or color),
    onColor = Color(OPAQUE or palette.getValue(FOREGROUND)),
    icon = { onColor, modifier -> KindShape(message, onColor, modifier) },
  )
}

private fun listenTo(board: NotificationBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
