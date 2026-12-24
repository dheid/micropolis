package micropolisj.presentation.compose.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.forecast.FailedPreview
import micropolisj.presentation.client.forecast.FinishedPreview
import micropolisj.presentation.client.forecast.ForecastRow
import micropolisj.presentation.client.forecast.ForecastRows
import micropolisj.presentation.client.forecast.NoPreview
import micropolisj.presentation.client.forecast.PreviewState
import micropolisj.presentation.client.forecast.RunningPreview
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.card.CardTitle
import micropolisj.presentation.compose.card.MapCard
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// wide enough for the changes near the place and in the city side by side
private val CARD_WIDTH = 640.dp

/**
 * What to do with a building that is only previewed: the card says that nothing is built yet, shows
 * the forecast once it is there and offers to build it or to close the card. [building] is the name
 * of what is previewed, [buildFocus] takes the keys to the button that builds, and with
 * [reducedMotion] the progress of the forecast stands still.
 */
@Composable
internal fun ForecastCard(
  building: String,
  preview: PreviewState,
  onBuild: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  buildFocus: FocusRequester = FocusRequester(),
  reducedMotion: Boolean = false,
  picture: @Composable () -> Unit = {},
) {
  val rows = rowsOf(preview)
  MapCard(
    CARD_WIDTH,
    modifier
      .onKeyEvent { event ->
        val closes = event.key == Key.Escape && event.type == KeyEventType.KeyDown
        if (closes) {
          onClose()
        }
        closes
      }
      .testTag("preview.card"),
  ) {
    CardTitle(guiText("preview.title", building), onClose, picture)
    Status(preview, rows)
    if (preview is RunningPreview) {
      Progress(reducedMotion)
    }
    if (preview is FinishedPreview) {
      ForecastTable(rows)
    }
    Text(
      guiText("preview.nothing_built", guiText("menu.options.tool_preview")),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.caption,
    )
    Buttons(onBuild, onClose, buildFocus)
  }
}

/** The rows of a finished forecast; a trial that could not build forecasts nothing. */
@Composable
private fun rowsOf(preview: PreviewState): List<ForecastRow> =
  if (preview is FinishedPreview) ForecastRows.from(preview.outcome(), LocalGuiLocale.current)
  else emptyList()

/** The state of the forecast; a screen reader hears it once it changes, with the whole result. */
@Composable
private fun Status(preview: PreviewState, rows: List<ForecastRow>) {
  val words =
    guiText(
      when (preview) {
        is RunningPreview -> "preview.forecasting"
        is FinishedPreview -> "preview.ready"
        is FailedPreview,
        is NoPreview -> "preview.failed"
      }
    )
  val around = guiText("preview.around")
  val city = guiText("preview.city")
  val result = rows.map {
    val near = it.around()?.let { value -> "$around ${spoken(value)}; " } ?: ""
    "${guiText(it.measure().labelKey)}: $near$city ${spoken(it.city())}."
  }
  val heard = (listOf(words) + result).joinToString(" ")
  Text(
    words,
    Modifier.testTag("preview.status").semantics {
      liveRegion = LiveRegionMode.Polite
      contentDescription = heard
    },
    style = MicropolisTheme.type.body,
  )
}

@Composable
private fun Buttons(onBuild: () -> Unit, onClose: () -> Unit, buildFocus: FocusRequester) {
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s, Alignment.End),
  ) {
    SecondaryButton(DialogAction(guiText("query.close"), onClose))
    Button(
      clicking(onBuild),
      Modifier.buttonFocusRing().focusRequester(buildFocus),
      shape = MicropolisTheme.shapes.button,
    ) {
      Text(guiText("preview.build"))
    }
  }
}
