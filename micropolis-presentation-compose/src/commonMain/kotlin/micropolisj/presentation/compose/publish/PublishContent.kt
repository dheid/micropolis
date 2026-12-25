package micropolisj.presentation.compose.publish

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.FoldedPart
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val WIDTH = 560.dp

/**
 * What publishing a result sends, above the buttons. "Close" is the default button, so that neither
 * Enter nor Escape ever sends anything.
 */
@Composable
public fun PublishContent(
  state: PublishState,
  onClose: () -> Unit,
  onPublish: () -> Unit,
  onAnotherName: () -> Unit,
  onChooseCountry: (String) -> Unit,
  onPrivacy: () -> Unit,
) {
  val texts = state.texts
  val status = remember { FocusRequester() }
  // the button that was pressed is off now, and a window without focus gets no keys
  LaunchedEffect(state.status, state.canPublish) {
    if (!state.canPublish && state.status.isNotEmpty()) status.requestFocus()
  }
  DialogButtons(
    DialogAction(texts.close, onClick = onClose),
    secondary =
      listOf(DialogAction(texts.publish, false, enabled = state.canPublish, onClick = onPublish)),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    width = WIDTH,
  ) {
    // that nothing is sent yet, until there is something else to say; it is one region, because a
    // screen reader only reads out changes of a region it knows
    Text(
      state.status.ifEmpty { texts.intro },
      Modifier.fillMaxWidth()
        .focusRequester(status)
        .focusRing()
        .focusable(enabled = state.status.isNotEmpty())
        .semantics { liveRegion = LiveRegionMode.Polite },
      style = if (state.status.isEmpty()) MicropolisTheme.type.body else MicropolisTheme.type.value,
    )
    Heading(texts.shownHeading)
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
      state.shown.forEach { row ->
        Line(row)
        when (row.control) {
          PublishControl.ANOTHER_NAME ->
            SecondaryButton(
              DialogAction(
                texts.anotherName,
                false,
                enabled = state.editable,
                onClick = onAnotherName,
              )
            )
          PublishControl.COUNTRY ->
            if (state.editable) {
              FoldedPart(texts.changeCountry, texts.expanded, texts.collapsed) {
                CountryPicker(
                  state.countries,
                  state.matching,
                  state.country,
                  state.texts.searchCountry,
                  state.texts.noCountry,
                  state.editable,
                  onChooseCountry,
                )
              }
            }
          PublishControl.NONE -> {}
        }
      }
    }
    Heading(texts.alsoHeading)
    state.alsoSent.forEach { row ->
      Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(row.label, style = MicropolisTheme.type.section)
        Text(row.value, style = MicropolisTheme.type.body)
      }
    }
    texts.notes.forEach { Text(it, style = MicropolisTheme.type.body) }
    Column {
      SecondaryButton(DialogAction(texts.privacy, onPrivacy))
      // shown in words too, for a computer that opens no browser
      Text(texts.address, style = MicropolisTheme.type.caption)
    }
  }
}

@Composable
private fun Heading(text: String) {
  Text(text, Modifier.semantics { heading() }, style = MicropolisTheme.type.heading)
}

/** A label and its value, which a screen reader reads as one. */
@Composable
private fun Line(row: PublishRow) {
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(
      row.label,
      Modifier.weight(1f),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.body,
    )
    Text(row.value, textAlign = TextAlign.End, style = MicropolisTheme.type.value)
  }
}
