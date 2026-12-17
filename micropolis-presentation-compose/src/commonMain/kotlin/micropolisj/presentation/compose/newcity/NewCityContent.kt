package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val PADDING = 16.dp
private val RELATED = 8.dp
private val OPEN_WIDTH = 220.dp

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
 * left, continuing or opening one on the right. The default button, which Enter presses and which
 * has the focus when the dialog opens, continues the last city if there is one and founds
 * otherwise. Escape calls [NewCityHandlers.onDismiss].
 */
@Composable
public fun NewCityContent(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  preview: @Composable () -> Unit,
) {
  val focus = remember { FocusRequester() }
  val continueOffered = view.continueName != null
  val defaultAction = if (continueOffered) handlers.onContinue else handlers.onFound
  LaunchedEffect(continueOffered) { focus.requestFocus() }
  Row(
    Modifier.padding(PADDING)
      .height(IntrinsicSize.Min)
      .onPreviewKeyEvent { event ->
        val escape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (escape) handlers.onDismiss()
        escape
      }
      .onKeyEvent { event ->
        val enter =
          event.type == KeyEventType.KeyDown &&
            (event.key == Key.Enter || event.key == Key.NumPadEnter)
        if (enter) defaultAction()
        enter
      },
    horizontalArrangement = Arrangement.spacedBy(PADDING),
  ) {
    FoundColumn(view, texts, handlers, preview, focus.takeUnless { continueOffered })
    VerticalDivider(Modifier.fillMaxHeight())
    OpenColumn(view, texts, handlers, focus.takeIf { continueOffered })
  }
}

@Composable
private fun Heading(text: String) {
  Text(text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun FoundColumn(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  preview: @Composable () -> Unit,
  defaultFocus: FocusRequester?,
) {
  Column(verticalArrangement = Arrangement.spacedBy(RELATED)) {
    Heading(texts.newCity)
    Row(
      horizontalArrangement = Arrangement.spacedBy(RELATED),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ArrowButton("‹", texts.previous, view.canGoPrevious, handlers.onPrevious)
      Box(Modifier.semantics { contentDescription = texts.preview }) { preview() }
      ArrowButton("›", texts.next, !view.busy, handlers.onNext)
    }
    Spacer(Modifier.height(RELATED))
    Heading(texts.difficulty)
    Row(
      Modifier.selectableGroup().semantics { contentDescription = texts.difficulty },
      horizontalArrangement = Arrangement.spacedBy(RELATED),
    ) {
      texts.levels.forEachIndexed { level, name ->
        Row(
          Modifier.selectable(
            view.level == level,
            role = Role.RadioButton,
            onClick = { handlers.onSelectLevel(level) },
          ),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RadioButton(view.level == level, onClick = null)
          Text(name)
        }
      }
    }
    Spacer(Modifier.height(RELATED))
    DefaultAwareButton(texts.play, view.continueName == null, handlers.onFound, defaultFocus)
  }
}

@Composable
private fun ArrowButton(symbol: String, name: String, enabled: Boolean, onClick: () -> Unit) {
  OutlinedButton(onClick, Modifier.semantics { contentDescription = name }, enabled = enabled) {
    Text(symbol)
  }
}

@Composable
private fun DefaultAwareButton(
  text: String,
  isDefault: Boolean,
  onClick: () -> Unit,
  focus: FocusRequester?,
  modifier: Modifier = Modifier,
) {
  val withFocus = if (focus == null) modifier else modifier.focusRequester(focus)
  if (isDefault) Button(onClick, withFocus) { Text(text) }
  else OutlinedButton(onClick, withFocus) { Text(text) }
}

@Composable
private fun OpenColumn(
  view: NewCityView,
  texts: NewCityTexts,
  handlers: NewCityHandlers,
  defaultFocus: FocusRequester?,
) {
  var noBrowser by remember { mutableStateOf(false) }
  Column(Modifier.width(OPEN_WIDTH), verticalArrangement = Arrangement.spacedBy(RELATED)) {
    if (view.continueName != null) {
      Heading(texts.continueTitle)
      Text(view.continueName.orEmpty())
      DefaultAwareButton(
        texts.continueTitle,
        true,
        handlers.onContinue,
        defaultFocus,
        Modifier.fillMaxWidth(),
      )
      HorizontalDivider()
    }
    Heading(texts.openCity)
    OpenButton(texts.load, handlers.onLoad)
    OpenButton(texts.samples, handlers.onSamples)
    OpenButton(texts.scenarios, handlers.onScenarios)
    Spacer(Modifier.weight(1f))
    OpenButton(
      "${texts.manual} ↗",
      { noBrowser = !handlers.onOpenManual() },
      Modifier.semantics { contentDescription = texts.manualOpensBrowser },
    )
    OpenButton(texts.settings, handlers.onSettings)
    if (noBrowser) {
      SelectionContainer { Text("${texts.noBrowser}\n${view.manualAddress}") }
    }
    if (view.showCancel) {
      Spacer(Modifier.height(PADDING))
      OpenButton(texts.cancel, handlers.onCancel)
    }
  }
}

@Composable
private fun OpenButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  OutlinedButton(onClick, modifier.fillMaxWidth()) { Text(text) }
}
