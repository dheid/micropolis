package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import java.util.Locale
import micropolisj.presentation.client.score.comparing.CountryChosen
import micropolisj.presentation.client.score.comparing.OnlineFilter
import micropolisj.presentation.client.score.comparing.OnlineModel
import micropolisj.presentation.client.score.comparing.OnlineView
import micropolisj.presentation.client.score.sharing.CountryChoices
import micropolisj.presentation.compose.dialog.Fact
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.publish.PublishCountry

/** The view of all players, as its [model] decided it; its choices start [focused] or not. */
@Composable
internal fun AllPlayersView(
  model: OnlineModel,
  view: OnlineView,
  focused: Boolean,
  onGroup: () -> Unit,
) {
  OnlineContent(
    listsState(view),
    onChoose = { choice, option -> model.choose(view.choices()[choice].filter(), option) },
    onChooseCountry = model::chooseCountry,
    onSelect = model::select,
    onGroup = onGroup,
    focused = focused,
  )
}

/** What the model shows, with the fixed texts of the view. */
@Composable
private fun listsState(view: OnlineView): OnlineListsState {
  val group = guiText("highscore.group.button")
  return OnlineListsState(
    if (view.on()) null else guiText("highscore.online.invite"),
    view.choices().map {
      HighscoreChoiceState(
        it.label(),
        it.options(),
        it.chosen(),
        more = if (it.filter() == OnlineFilter.GROUP) group else null,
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
          details.about(),
          details.rows().map { Fact(it.label(), it.value()) },
        )
      }
      .orElse(null),
  )
}

@Composable
private fun countryState(country: CountryChosen): OnlineCountryState {
  val locale = Locale.getDefault(Locale.Category.FORMAT)
  val countries = country.countries()
  return OnlineCountryState(
    country.label(),
    guiText("highscore.publish.country.search"),
    guiText("highscore.publish.country.nothing"),
    countries.map { PublishCountry(it.code(), it.name()) },
    { query ->
      CountryChoices.matching(countries, query, locale).map { PublishCountry(it.code(), it.name()) }
    },
    country.code(),
  )
}
