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
import androidx.compose.material3.HorizontalDivider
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
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val OPEN_WIDTH = 220.dp
private val PREVIEW_SHAPE = RoundedCornerShape(8.dp)
private val OPEN_SHAPE = RoundedCornerShape(8.dp)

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
  val continueTitle: String,
)

/**
 * What the dialog shows of the state it does not keep: the selected difficulty [level], whether a
 * map [canGoPrevious], whether a map is being generated ([busy]), the city to continue
 * ([continueName], null if there is none), the [manualAddress] shown where no browser starts and
 * whether a cancel button is offered ([showCancel]).
 */
public data class NewCityView(
  val level: Int,
  val canGoPrevious: Boolean,
  val busy: Boolean,
  val continueName: String?,
  val manualAddress: String,
  val showCancel: Boolean,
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
)

/**
 * The "new city" dialog: founding a city on the map drawn by [preview] with a difficulty on the
 * left, continuing or opening one on the right, the actions in the row below. The default button
 * continues the last city if there is one and founds otherwise. Escape calls
 * [NewCityHandlers.onDismiss].
 */
@Composable
public fun NewCityContent(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  preview: @Composable () -> Unit,
) {
  val found = DialogAction(texts.play, handlers.onFound)
  val continued = DialogAction(texts.continueTitle, handlers.onContinue)
  val continueOffered = view.continueName != null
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
      OpenColumn(view, texts, handlers)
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
) {
  var noBrowser by remember { mutableStateOf(false) }
  Column(
    Modifier.width(OPEN_WIDTH),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    if (view.continueName != null) {
      Heading(texts.continueTitle)
      Text(view.continueName.orEmpty())
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
    Heading(texts.openCity)
    OpenButton(OpenIcon.FOLDER, texts.load, handlers.onLoad)
    OpenButton(OpenIcon.CITIES, texts.samples, handlers.onSamples)
    OpenButton(OpenIcon.FLAG, texts.scenarios, handlers.onScenarios)
    Spacer(Modifier.weight(1f))
    LinkButton(
      "${texts.manual} ↗",
      { noBrowser = !handlers.onOpenManual() },
      Modifier.semantics { contentDescription = texts.manualOpensBrowser },
    )
    LinkButton(texts.settings, handlers.onSettings)
    if (noBrowser) {
      SelectionContainer { Text("${texts.noBrowser}\n${view.manualAddress}") }
    }
  }
}

@Composable
private fun OpenButton(icon: OpenIcon, text: String, onClick: () -> Unit) {
  OutlinedButton(
    onClick,
    Modifier.fillMaxWidth().focusRing(),
    shape = OPEN_SHAPE,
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
