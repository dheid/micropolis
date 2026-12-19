package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val OPEN_WIDTH = 220.dp

// wide enough for the name and the time a recent city was saved beside its thumbnail
private val RECENT_WIDTH = 300.dp
private val PREVIEW_SHAPE = RoundedCornerShape(8.dp)

/** The texts of the "new city" dialog. */
public data class NewCityTexts(
  val newCity: String,
  val preview: String,
  val previous: String,
  val next: String,
  val difficulty: String,
  val levels: List<String>,
  val play: String,
  val openCity: String,
  val load: String,
  val samples: String,
  val scenarios: String,
  val manual: String,
  val manualOpensBrowser: String,
  val noBrowser: String,
  val settings: String,
  val cancel: String,
  val continuePlaying: String,
  val continueCity: (String) -> String,
)

/**
 * What the dialog shows of the state it does not keep: the selected difficulty [level], whether a
 * map [canGoPrevious], whether a map is being generated ([busy]), the [manualAddress] shown where
 * no browser starts, whether a cancel button is offered ([showCancel]), the [recent] cities to
 * continue, newest first, and which of them is selected ([selectedRecent]).
 */
public data class NewCityView(
  val level: Int,
  val canGoPrevious: Boolean,
  val busy: Boolean,
  val manualAddress: String,
  val showCancel: Boolean,
  val recent: List<RecentCityRow>,
  val selectedRecent: Int,
)

/** What the controls of the dialog do. [onOpenManual] answers whether a browser started. */
public data class NewCityHandlers(
  val onPrevious: () -> Unit,
  val onNext: () -> Unit,
  val onSelectLevel: (Int) -> Unit,
  val onFound: () -> Unit,
  val onContinue: () -> Unit,
  val onLoad: () -> Unit,
  val onSamples: () -> Unit,
  val onScenarios: () -> Unit,
  val onSettings: () -> Unit,
  val onOpenManual: () -> Boolean,
  val onCancel: () -> Unit,
  val onDismiss: () -> Unit,
  val onSelectRecent: (Int) -> Unit,
)

/**
 * The "new city" dialog: founding a city on the map drawn by [preview] with a difficulty on the
 * left, continuing or opening one on the right, the actions in the row below. The default button
 * continues the selected recent city if there is one and founds otherwise; [thumbnail] draws the
 * small map of a recent city by its index. Escape calls [NewCityHandlers.onDismiss].
 */
@Composable
public fun NewCityContent(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit = {},
  preview: @Composable () -> Unit,
) {
  val found = DialogAction(texts.play, handlers.onFound)
  val selected = view.recent.getOrNull(view.selectedRecent)
  val continueOffered = selected != null
  val continued = DialogAction(texts.continueCity(selected?.name.orEmpty()), handlers.onContinue)
  DialogButtons(
    primary = if (continueOffered) continued else found,
    cancel = DialogAction(texts.cancel, handlers.onCancel).takeIf { view.showCancel },
    secondary = listOfNotNull(found.takeIf { continueOffered }),
    onEscape = handlers.onDismiss,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    Row(
      Modifier.height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l),
    ) {
      FoundColumn(view, texts, handlers, preview)
      VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
      OpenColumn(view, texts, handlers, thumbnail)
    }
  }
}

@Composable
private fun Heading(text: String) {
  Text(text, style = MicropolisTheme.type.section)
}

@Composable
private fun FoundColumn(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  preview: @Composable () -> Unit,
) {
  Column(
    verticalArrangement =
      Arrangement.spacedBy(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs)
  ) {
    Heading(texts.newCity)
    // at least as wide as both arrows, so that they never cover each other
    Box(Modifier.widthIn(min = ARROW_ROOM * 2), contentAlignment = Alignment.Center) {
      Box(
        Modifier.clip(PREVIEW_SHAPE)
          .border(
            MicropolisTheme.sizes.divider,
            MaterialTheme.colorScheme.outlineVariant,
            PREVIEW_SHAPE,
          )
          .semantics { contentDescription = texts.preview }
      ) {
        preview()
      }
      ArrowButton(
        ArrowDirection.PREVIOUS,
        texts.previous,
        view.canGoPrevious,
        handlers.onPrevious,
        Modifier.align(Alignment.CenterStart),
      )
      ArrowButton(
        ArrowDirection.NEXT,
        texts.next,
        !view.busy,
        handlers.onNext,
        Modifier.align(Alignment.CenterEnd),
      )
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Heading(texts.difficulty)
      SegmentedChoice(
        texts.levels.indices.toList(),
        view.level,
        { texts.levels[it] },
        texts.difficulty,
        onChoose = handlers.onSelectLevel,
      )
    }
  }
}

@Composable
private fun OpenColumn(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  thumbnail: @Composable (Int) -> Unit,
) {
  var noBrowser by remember { mutableStateOf(false) }
  Column(
    Modifier.width(if (view.recent.isEmpty()) OPEN_WIDTH else RECENT_WIDTH),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    if (view.recent.isNotEmpty()) {
      Heading(texts.continuePlaying)
      RecentCities(view.recent, view.selectedRecent, handlers, thumbnail)
      Spacer(Modifier.height(MicropolisTheme.spacing.xs))
    }
    Heading(texts.openCity)
    OpenButton(OpenIcon.FOLDER, texts.load, handlers.onLoad)
    OpenButton(OpenIcon.CITIES, texts.samples, handlers.onSamples)
    OpenButton(OpenIcon.FLAG, texts.scenarios, handlers.onScenarios)
    Spacer(Modifier.weight(1f))
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
      LinkButton(
        "${texts.manual} ↗",
        { noBrowser = !handlers.onOpenManual() },
        Modifier.semantics { contentDescription = texts.manualOpensBrowser },
      )
      LinkButton(texts.settings, handlers.onSettings)
    }
    if (noBrowser) {
      SelectionContainer { Text("${texts.noBrowser}\n${view.manualAddress}") }
    }
  }
}

@Composable
private fun OpenButton(icon: OpenIcon, text: String, onClick: () -> Unit) {
  OutlinedButton(
    onClick,
    Modifier.fillMaxWidth().buttonFocusRing(),
    shape = MicropolisTheme.shapes.button,
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
    contentPadding =
      PaddingValues(horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
  ) {
    OpenIconImage(icon)
    Spacer(Modifier.width(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs))
    Text(text, Modifier.weight(1f))
  }
}

@Composable
private fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  TextButton(
    onClick,
    modifier.focusRing(),
    contentPadding = PaddingValues(horizontal = MicropolisTheme.spacing.xs),
  ) {
    Text(text)
  }
}
