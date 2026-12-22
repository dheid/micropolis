package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.Optional
import java.util.concurrent.CompletionStage
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.history.MomentPreview
import micropolisj.presentation.client.history.TimeTravelChoice
import micropolisj.presentation.client.history.TimeTravelEntry
import micropolisj.presentation.client.history.TimeTravelView
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.timetravel.Comparison
import micropolisj.presentation.compose.timetravel.MomentItem
import micropolisj.presentation.compose.timetravel.TimeTravelContent
import micropolisj.presentation.compose.timetravel.TimeTravelTexts

/**
 * Shows the moments of [view] in a dialog of [host] ([TimeTravelContent] in the colors of [theme]
 * at the interface size [zoom]); completes with what the player asks for, or empty. Java cannot
 * build composables, so this function hosts them.
 */
public fun chooseMoment(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  view: TimeTravelView,
): CompletionStage<Optional<TimeTravelChoice>> =
  host.ask<Optional<TimeTravelChoice>>(dialogTitle("timetravel.title"), Optional.empty()) { answer
    ->
    Themed(theme, zoom) { TimeTravelChooserContent(view, answer) }
  }

@Composable
private fun TimeTravelChooserContent(
  view: TimeTravelView,
  onDone: (Optional<TimeTravelChoice>) -> Unit,
) {
  val names =
    listOf(
      guiText("timetravel.date"),
      guiText("timetravel.population"),
      guiText("timetravel.funds"),
    )
  val items = view.entries().map { item(it, view, names) }
  val texts =
    TimeTravelTexts(
      list = guiText("timetravel.list"),
      preview = guiText("timetravel.preview"),
      then = guiText("timetravel.then"),
      now = guiText("timetravel.now"),
      go = guiText("timetravel.go"),
      cancel = guiText("timetravel.cancel"),
      discard = guiText("timetravel.discard"),
    )
  TimeTravelContent(
    items,
    texts,
    onGo = { onDone(Optional.of(TimeTravelChoice(it, false))) },
    onCancel = { onDone(Optional.empty()) },
    onDiscard = { onDone(Optional.of(TimeTravelChoice(it, true))) },
  ) { index ->
    val tiles = remember(index) { MomentPreview.tiles(view.entries()[index].moment()) }
    MapThumbnail(tiles, view.graphics())
  }
}

private fun item(entry: TimeTravelEntry, view: TimeTravelView, names: List<String>): MomentItem {
  val then = entry.facts()
  val now = view.now()
  return MomentItem(
    "${entry.branchName()}: ${then.date()}, ${entry.reason()}",
    listOf(
      Comparison(names[0], then.date(), now.date()),
      Comparison(names[1], then.population(), now.population()),
      Comparison(names[2], then.funds(), now.funds()),
    ),
    view.canDiscard(entry),
  )
}
