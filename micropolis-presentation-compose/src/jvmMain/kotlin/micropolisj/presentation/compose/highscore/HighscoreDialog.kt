package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.HighscoreView
import micropolisj.presentation.client.score.listing.ScoreFilter
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

// room for the four columns with a long city name
private val DIALOG_WIDTH = 640.dp

/**
 * Shows the highscores of [model] in a dialog of [host], in the colors of [theme] at the interface
 * size [zoom]; the stage completes once it is closed.
 */
public fun showHighscores(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  model: HighscoreModel,
): CompletionStage<Unit> =
  host.askThemed("highscore.title", theme, zoom, Unit) { answer ->
    HighscoreScreen(model) { answer(Unit) }
  }

/** The highscores of [model] above the button that closes them. */
@Composable
internal fun HighscoreScreen(model: HighscoreModel, onClose: () -> Unit) {
  val view by
    rememberModelState(model, HighscoreModel::view) { listed, changed ->
      val leave = listed.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  val state = highscoreState(view)
  DialogButtons(
    DialogAction(guiText("highscore.close"), onClick = onClose),
    width = DIALOG_WIDTH,
  ) {
    HighscoreContent(
      state,
      onChoose = { choice, option -> model.choose(view.choices()[choice].filter(), option) },
      onSelect = model::select,
    )
  }
}

/** What the model shows, with the fixed texts of the window. */
@Composable
private fun highscoreState(view: HighscoreView): HighscoreState =
  HighscoreState(
    HighscoreTexts(
      guiText("highscore.list"),
      guiText("highscore.column.rank"),
      view.valueHeading(),
      guiText("highscore.column.city"),
      guiText("highscore.column.date"),
      guiText("highscore.this_city"),
    ),
    view.choices().map {
      HighscoreChoiceState(
        it.label(),
        it.options(),
        it.chosen(),
        inMenu = it.filter() == ScoreFilter.CATEGORY,
      )
    },
    view.rows().map {
      HighscoreRowState(
        it.rank(),
        it.value(),
        it.city(),
        it.date(),
        it.thisCity(),
        it.spoken(),
      )
    },
    view.selected(),
    view.standing(),
    if (!view.reading() && view.rows().isEmpty()) guiText("highscore.empty") else null,
    view.note().orElse(null),
  )
