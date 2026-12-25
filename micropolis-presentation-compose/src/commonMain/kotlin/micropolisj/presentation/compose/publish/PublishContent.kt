package micropolisj.presentation.compose.publish

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.CompactDialog
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.Facts
import micropolisj.presentation.compose.dialog.FoldedPart
import micropolisj.presentation.compose.dialog.LinkButton
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.theme.MicropolisTheme

private val WIDTH = 480.dp

private val LABEL_WIDTH = 120.dp

private const val FACT_COLUMNS = 2

private const val SEPARATOR = " · "

// an arrow that leads out of the game, as on web pages
private const val LEAVES_THE_GAME = " ↗"

/**
 * What publishing a result sends, above the buttons. "Close" is the default button, so that neither
 * Enter nor Escape ever sends anything. Once nothing is left to decide, only what came of it is
 * shown.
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
  CompactDialog {
    DialogButtons(
      DialogAction(texts.close, onClick = onClose),
      secondary =
        if (state.settled) emptyList()
        else
          listOf(
            DialogAction(texts.publish, false, enabled = state.canPublish, onClick = onPublish)
          ),
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      footerStart =
        if (state.settled) null
        else {
          { LinkButton(texts.privacy, LEAVES_THE_GAME, onClick = onPrivacy) }
        },
      width = WIDTH,
    ) {
      Status(state)
      if (!state.settled) {
        Heading(texts.shownHeading)
        Shown(state, onAnotherName, onChooseCountry)
        FoldedPart(texts.more, texts.expanded, texts.collapsed) {
          Facts(state.more, FACT_COLUMNS)
          Text(texts.onePerList, style = MicropolisTheme.type.caption)
          // in words too, for a computer that opens no browser
          Text(texts.address, style = MicropolisTheme.type.caption)
        }
        Heading(texts.alsoHeading)
        state.alsoSent.forEach { Text(it, style = MicropolisTheme.type.body) }
      }
    }
  }
}

/**
 * That nothing is sent yet, until there is something else to say; it is one region, because a
 * screen reader only reads out changes of a region it knows.
 */
@Composable
private fun Status(state: PublishState) {
  val focus = remember { FocusRequester() }
  // the button that was pressed is off now, and a window without focus gets no keys
  LaunchedEffect(state.status, state.canPublish) {
    if (!state.canPublish && state.status.isNotEmpty()) focus.requestFocus()
  }
  Text(
    state.status.ifEmpty { state.texts.intro },
    Modifier.fillMaxWidth()
      .focusRequester(focus)
      .focusRing()
      .focusable(enabled = state.status.isNotEmpty())
      .semantics { liveRegion = LiveRegionMode.Polite },
    style = MicropolisTheme.type.body,
  )
}

@Composable
private fun Shown(
  state: PublishState,
  onAnotherName: () -> Unit,
  onChooseCountry: (String) -> Unit,
) {
  val texts = state.texts
  Labelled(texts.result) {
    Text(
      buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(state.value) }
        state.board.forEach { append(SEPARATOR + it) }
      },
      style = MicropolisTheme.type.value,
    )
  }
  Labelled(texts.name) {
    Text(state.name, Modifier.weight(1f), style = MicropolisTheme.type.value)
    // the button, not its ring, ends at the margin
    Box(Modifier.offset(x = focusRingRoom())) {
      SecondaryButton(
        DialogAction(texts.anotherName, false, enabled = state.canPublish, onClick = onAnotherName)
      )
    }
  }
  Labelled(texts.country) {
    val name = state.countries.first { it.code == state.country }.name
    CountryMenu(
      state.countries,
      state.matching,
      state.country,
      texts.searchCountry,
      texts.noCountry,
      name,
      "${texts.country}: $name",
      state.canPublish,
      onChoose = onChooseCountry,
    )
  }
}

@Composable
private fun Heading(text: String) {
  Text(text, Modifier.semantics { heading() }, style = MicropolisTheme.type.heading)
}

/** [content] behind its [label], one below the other for all labels. */
@Composable
private fun Labelled(
  label: String,
  content: @Composable RowScope.() -> Unit,
) {
  Row(
    Modifier.fillMaxWidth().heightIn(min = MicropolisTheme.sizes.target),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      label,
      Modifier.width(LABEL_WIDTH),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.body,
    )
    content()
  }
}
