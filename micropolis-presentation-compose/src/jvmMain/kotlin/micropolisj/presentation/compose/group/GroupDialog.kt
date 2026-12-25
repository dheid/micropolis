package micropolisj.presentation.compose.group

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.comparing.GroupModel
import micropolisj.presentation.client.score.comparing.GroupView
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.report.copyText

/**
 * Shows the group of friends of [model] in a dialog of [host] over the highscores. The stage
 * completes once it is closed.
 */
public fun askGroup(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  model: GroupModel,
): CompletionStage<Unit> =
  host.askThemed("highscore.group.title", theme, zoom, Unit) { answer ->
    GroupScreen(model, ::copyText) { answer(Unit) }
  }

/** The dialog of [model]. */
@Composable
internal fun GroupScreen(model: GroupModel, copy: (String) -> Unit, onClose: () -> Unit) {
  // what was left open the last time is over
  LaunchedEffect(model) { model.reset() }
  val view by
    rememberModelState(model, GroupModel::view) { shown, changed ->
      val leave = shown.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  GroupContent(
    groupState(view),
    onClose,
    onStart = model::start,
    onJoin = model::join,
    onCopy = copy,
    onAskToLeave = model::askToLeave,
    onLeave = model::leave,
    onStay = model::reset,
  )
}

@Composable
private fun groupState(view: GroupView): GroupState =
  GroupState(
    GroupTexts(
      intro = guiText("highscore.group.intro"),
      notes =
        listOf(
          guiText("highscore.group.sent"),
          guiText("highscore.group.results"),
          guiText("highscore.group.challenge"),
        ),
      fold = guiText("highscore.group.fold"),
      expanded = guiText("highscore.rules.expanded"),
      collapsed = guiText("highscore.rules.collapsed"),
      start = guiText("highscore.group.start"),
      enter = guiText("highscore.group.enter"),
      join = guiText("highscore.group.join"),
      code = guiText("highscore.group.code"),
      copy = guiText("highscore.group.copy"),
      copied = guiText("highscore.group.copied"),
      leave = guiText("highscore.group.leave"),
      question = guiText("highscore.group.leave.question"),
      confirm = guiText("highscore.group.leave.confirm"),
      stay = guiText("highscore.group.stay"),
      close = guiText("highscore.close"),
    ),
    view.code().orElse(null),
    view.problem().orElse(null),
    view.leaving(),
  )
