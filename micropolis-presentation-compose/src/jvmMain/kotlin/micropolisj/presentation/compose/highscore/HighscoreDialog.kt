package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.ConfirmedWithdrawal
import micropolisj.presentation.client.score.listing.CourseChart
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.HighscoreRules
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
import micropolisj.presentation.compose.report.copyText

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
  publish: (ScoreEntry) -> CompletionStage<Unit> = NOT_PUBLISHED,
  withdrawal: ConfirmedWithdrawal? = null,
): CompletionStage<Unit> =
  host.askThemed("highscore.title", theme, zoom, Unit) { answer ->
    HighscoreScreen(model, removal, publish = publish, withdrawal = withdrawal) { answer(Unit) }
  }

private val NOT_PUBLISHED: (ScoreEntry) -> CompletionStage<Unit> = {
  CompletableFuture.completedStage(Unit)
}

/** The highscores of [model] above the button that closes them. */
@Composable
internal fun HighscoreScreen(
  model: HighscoreModel,
  removal: ResultRemoval,
  copy: (String) -> Unit = ::copyText,
  publish: (ScoreEntry) -> CompletionStage<Unit> = NOT_PUBLISHED,
  withdrawal: ConfirmedWithdrawal? = null,
  onClose: () -> Unit,
) {
  val view by
    rememberModelState(model, HighscoreModel::view) { listed, changed ->
      val leave = listed.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  val state = highscoreState(view, withdrawal != null)
  DialogButtons(
    DialogAction(guiText("highscore.close"), onClick = onClose),
    width = if (state.details == null) DIALOG_WIDTH else WIDE_DIALOG_WIDTH,
  ) {
    HighscoreContent(
      state,
      onChoose = { choice, option -> model.choose(view.choices()[choice].filter(), option) },
      onSelect = model::select,
      onRemove = { model.removeMarked(removal) },
      onCopy = copy,
      onPublish = {
        model.marked().ifPresent { publish(it).thenRun { model.questionAnswered() } }
      },
      onUnpublish = {
        model.marked().ifPresent { entry ->
          withdrawal?.remove(entry)?.thenRun { model.questionAnswered() }
        }
      },
      onCopyKey = {
        model.marked().ifPresent { entry -> withdrawal?.keyLine(entry)?.ifPresent(copy) }
      },
    )
  }
}

/** What the model shows, with the fixed texts of the window. */
@Composable
private fun highscoreState(view: HighscoreView, canWithdraw: Boolean): HighscoreState {
  val aids = guiText("highscore.filter.aids")
  val remove = guiText("highscore.remove")
  val challenge = guiText("highscore.challenge.button")
  val copied = guiText("highscore.challenge.copied")
  val publishButton = guiText("highscore.publish.button")
  val published =
    HighscorePublishedState(
      guiText("highscore.unpublish.button"),
      guiText("highscore.unpublish.key"),
      guiText("highscore.unpublish.key.hint"),
      guiText("highscore.unpublish.key.copied"),
    )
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
        it.online(),
      )
    },
    view.selected(),
    view.standing(),
    if (!view.reading() && view.rows().isEmpty()) guiText("highscore.empty") else null,
    view.note().orElse(null),
    view
      .details()
      .map { details ->
        val passedOn = details.challenge().map { HighscoreChallengeState(challenge, it, copied) }
        val online = view.online().orElse(null)
        detailsState(
          details,
          aids,
          remove,
          passedOn.orElse(null),
          online?.sentence().orEmpty(),
          if (online?.publishable() == true) publishButton else null,
          if (canWithdraw && online?.removable() == true) published else null,
          online?.busy() == true,
        )
      }
      .orElse(null),
    view.questionsAnswered(),
    HighscoreRulesState(
      guiText("highscore.rules.link"),
      guiText("highscore.rules.expanded"),
      guiText("highscore.rules.collapsed"),
      HighscoreRules.sentences(),
    ),
  )
}

private fun detailsState(
  details: ResultDetails,
  aids: String,
  remove: String,
  challenge: HighscoreChallengeState?,
  online: String,
  publish: String?,
  published: HighscorePublishedState?,
  busy: Boolean,
) =
  HighscoreDetailsState(
    details.city(),
    details.rows().map { HighscoreDetailState(it.label(), it.value()) },
    aids,
    details.aids(),
    details.chart().map { chartState(it) }.orElse(null),
    remove,
    challenge,
    online,
    publish,
    published,
    busy,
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
