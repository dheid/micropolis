package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import java.util.Locale
import micropolisj.presentation.client.score.comparing.CountryChosen
import micropolisj.presentation.client.score.comparing.OnlineFilter
import micropolisj.presentation.client.score.comparing.OnlineModel
import micropolisj.presentation.client.score.comparing.OnlineView
import micropolisj.presentation.client.score.sharing.CountryChoices
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.publish.PublishCountry
import micropolisj.presentation.compose.rememberModelState

/** The view of all players, as [model] decides it. */
@Composable
internal fun AllPlayersView(model: OnlineModel, onGroup: () -> Unit) {
  val view by
    rememberModelState(model, OnlineModel::view) { listed, changed ->
      val leave = listed.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  OnlineContent(
    listsState(view),
    onSwitchOn = model::switchOn,
    onChoose = { choice, option -> model.choose(view.choices()[choice].filter(), option) },
    onChooseCountry = model::chooseCountry,
    onSelect = model::select,
    onGroup = onGroup,
  )
}

/** What the model shows, with the fixed texts of the view. */
@Composable
private fun listsState(view: OnlineView): OnlineListsState =
  OnlineListsState(
    view.on(),
    listOf(guiText("highscore.online.invite.load"), guiText("highscore.online.invite.sent")),
    guiText("highscore.online.show"),
    view.choices().map {
      HighscoreChoiceState(
        it.label(),
        it.options(),
        it.chosen(),
        inMenu = it.filter() == OnlineFilter.CATEGORY || it.filter() == OnlineFilter.GROUP,
      )
    },
    view.country().orElse(null)?.let { countryState(it) },
    view.aidsNote().orElse(null),
    view.summary(),
    view.status(),
    HighscoreTexts(
      guiText("highscore.list"),
      guiText("highscore.column.rank"),
      view.valueHeading(),
      guiText("highscore.column.name"),
      guiText("highscore.column.date"),
      "",
    ),
    view.rows().map {
      HighscoreRowState(
        it.rank(),
        it.value(),
        it.name(),
        it.date(),
        it.own(),
        it.spoken(),
        it.country(),
        it.gap(),
      )
    },
    view.selected(),
    view
      .details()
      .map { details ->
        OnlineDetailsState(
          details.title(),
          details.rows().map { HighscoreDetailState(it.label(), it.value()) },
        )
      }
      .orElse(null),
    guiText("highscore.group.button"),
  )

@Composable
private fun countryState(country: CountryChosen): OnlineCountryState {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  val countries = country.countries()
  return OnlineCountryState(
    country.label(),
    guiText("highscore.rules.expanded"),
    guiText("highscore.rules.collapsed"),
    guiText("highscore.publish.country.search"),
    guiText("highscore.publish.country.nothing"),
    countries.map { PublishCountry(it.code(), it.name()) },
    { query ->
      CountryChoices.matching(countries, query, locale).map { PublishCountry(it.code(), it.name()) }
    },
    country.code(),
  )
}
