package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.listing.CourseChart
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.HighscoreView
import micropolisj.presentation.client.score.listing.ResultDetails
import micropolisj.presentation.client.score.listing.ResultRemoval
import micropolisj.presentation.client.score.listing.ScoreFilter
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

// room for the four columns with a long city name
private val DIALOG_WIDTH = 640.dp

// and for the story of the marked result beside them
private val WIDE_DIALOG_WIDTH = 1040.dp

/**
 * Shows the highscores of [model] in a dialog of [host], in the colors of [theme] at the interface
 * size [zoom]; the stage completes once it is closed.
 */
public fun showHighscores(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  model: HighscoreModel,
  removal: ResultRemoval,
): CompletionStage<Unit> =
  host.askThemed("highscore.title", theme, zoom, Unit) { answer ->
    HighscoreScreen(model, removal) { answer(Unit) }
  }

/** The highscores of [model] above the button that closes them. */
@Composable
internal fun HighscoreScreen(model: HighscoreModel, removal: ResultRemoval, onClose: () -> Unit) {
  val view by
    rememberModelState(model, HighscoreModel::view) { listed, changed ->
      val leave = listed.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  val state = highscoreState(view)
  DialogButtons(
    DialogAction(guiText("highscore.close"), onClick = onClose),
    width = if (state.details == null) DIALOG_WIDTH else WIDE_DIALOG_WIDTH,
  ) {
    HighscoreContent(
      state,
      onChoose = { choice, option -> model.choose(view.choices()[choice].filter(), option) },
      onSelect = model::select,
      onRemove = { model.removeMarked(removal) },
    )
  }
}

/** What the model shows, with the fixed texts of the window. */
@Composable
private fun highscoreState(view: HighscoreView): HighscoreState {
  val aids = guiText("highscore.filter.aids")
  val remove = guiText("highscore.remove")
  return HighscoreState(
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
    view.details().map { detailsState(it, aids, remove) }.orElse(null),
    view.removalsAnswered(),
  )
}

private fun detailsState(details: ResultDetails, aids: String, remove: String) =
  HighscoreDetailsState(
    details.city(),
    details.rows().map { HighscoreDetailState(it.label(), it.value()) },
    aids,
    details.aids(),
    details.chart().map { chartState(it) }.orElse(null),
    remove,
  )

private fun chartState(chart: CourseChart) =
  HighscoreChartState(
    chart.title(),
    chart.own(),
    chart.best(),
    chart.ownName(),
    chart.bestName(),
    chart.top(),
    chart.firstYear(),
    chart.lastYear(),
    chart.sentences(),
  )
