package micropolisj.presentation.compose.publish

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.score.sharing.CountryChoice
import micropolisj.presentation.client.score.sharing.CountryChoices
import micropolisj.presentation.client.score.sharing.PublishModel
import micropolisj.presentation.client.score.sharing.PublishView
import micropolisj.presentation.client.score.sharing.ShownField
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

private const val PRIVACY = "https://micropolis.daniel-heid.de/privacy/"

/**
 * Shows what publishing a result sends, in a dialog of [host] over the highscores; [open] opens the
 * privacy policy. The stage completes once the dialog is closed, which sends nothing by itself.
 */
public fun askPublish(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  model: PublishModel,
  open: (String) -> Unit,
): CompletionStage<Unit> =
  host.askThemed("highscore.publish.title", theme, zoom, Unit) { answer ->
    PublishScreen(model, open) { answer(Unit) }
  }

/** The dialog of [model]. */
@Composable
internal fun PublishScreen(model: PublishModel, open: (String) -> Unit, onClose: () -> Unit) {
  val view by
    rememberModelState(model, PublishModel::view) { published, changed ->
      val leave = published.subscribe { changed() }
      val detach = { leave.run() }
      detach
    }
  PublishContent(
    publishState(view),
    onClose,
    onPublish = model::publish,
    onAnotherName = model::anotherName,
    onChooseCountry = model::chooseCountry,
    onPrivacy = { open(PRIVACY) },
  )
}

@Composable
private fun publishState(view: PublishView): PublishState {
  val locale = LocalGuiLocale.current
  val countries = view.countries()
  return PublishState(
    publishTexts(),
    view.shown().map(::row) + view.facts().map { PublishRow(it.label(), it.value()) },
    view.alsoSent().map(::row),
    countries.map(::country),
    { query -> CountryChoices.matching(countries, query, locale).map(::country) },
    countries[view.country()].code(),
    view.status(),
    view.canPublish(),
    view.editable(),
  )
}

@Composable
private fun publishTexts() =
  PublishTexts(
    intro = guiText("highscore.publish.intro"),
    shownHeading = guiText("highscore.publish.shown"),
    anotherName = guiText("highscore.publish.another"),
    changeCountry = guiText("highscore.publish.country.change"),
    expanded = guiText("highscore.rules.expanded"),
    collapsed = guiText("highscore.rules.collapsed"),
    searchCountry = guiText("highscore.publish.country.search"),
    noCountry = guiText("highscore.publish.country.nothing"),
    alsoHeading = guiText("highscore.publish.also"),
    notes = listOf(guiText("highscore.publish.check"), guiText("highscore.publish.one")),
    privacy = guiText("highscore.publish.privacy"),
    address = PRIVACY,
    publish = guiText("highscore.publish.send"),
    close = guiText("highscore.close"),
  )

private fun row(field: ShownField) =
  PublishRow(
    field.label(),
    field.value(),
    when (field.field()) {
      "name" -> PublishControl.ANOTHER_NAME
      "country" -> PublishControl.COUNTRY
      else -> PublishControl.NONE
    },
  )

private fun country(choice: CountryChoice) = PublishCountry(choice.code(), choice.name())
