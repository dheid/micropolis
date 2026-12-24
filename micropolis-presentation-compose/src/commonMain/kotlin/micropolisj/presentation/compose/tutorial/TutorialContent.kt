package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.FormScrollbar
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// a card lower than this saves room above and below its text, so that two lines of it show
private val LOW_CARD = 280.dp

/**
 * A step of the tutorial in the words of the card: where it stands in the lesson ([progress]), what
 * it is about ([title]) and what to do ([text]), the confirmation once it is [done], and the labels
 * of the buttons. [number] tells steps apart, so that each one begins at the top of its text.
 */
public data class TutorialStep(
  val number: Int,
  val progress: String,
  val title: String,
  val text: String,
  val done: String?,
  val back: String,
  val forward: String,
  val end: String,
)

/** What the buttons of a step do; without [onBack] there is no step before. */
public data class TutorialStepActions(
  val onBack: (() -> Unit)?,
  val onForward: () -> Unit,
  val onEnd: () -> Unit,
)

/**
 * The card of a step of the tutorial. Its buttons stand at the bottom right, the way on last, and
 * the text above them scrolls where the card is too low for it. A low card puts the way to end the
 * lesson beside the number of the step and saves room around its parts, so that the text shows. A
 * new step is announced to screen readers, and so is that it is done.
 */
@Composable
public fun TutorialContent(step: TutorialStep, actions: TutorialStepActions) {
  val forwardFocus = remember { FocusRequester() }
  BoxWithConstraints {
    val low = maxHeight < LOW_CARD
    val endFocus = rememberKeptFocus(low)
    CardBody(
      step.number,
      low,
      "tutorial.step",
      header = {
        if (low) ProgressAndEnd(step, actions.onEnd, endFocus) else Progress(step.progress)
      },
      footer = {
        // one column, so that the confirmation costs no room while there is none
        Column {
          // there before it says anything, so that a screen reader notices what appears in it
          Box(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
            if (step.done != null) {
              Done(step.done)
            }
          }
          StepButtons(step, actions, forwardFocus, endFocus.takeUnless { low })
        }
      },
    ) {
      Title(step.title)
      Text(step.text, style = MicropolisTheme.type.body)
    }
  }
}

/**
 * The focus of a button that leaves one place for another when [place] changes: the button gets it
 * back in its new place.
 */
@Composable
private fun rememberKeptFocus(place: Any): KeptFocus {
  val focus = remember { KeptFocus() }
  // asked before the button leaves its old place, which takes the focus off it
  val held = remember(place) { focus.held }
  LaunchedEffect(place) {
    if (held) {
      focus.requester.requestFocus()
    }
  }
  return focus
}

private class KeptFocus {
  val requester = FocusRequester()
  var held = false
}

private fun Modifier.keeping(focus: KeptFocus): Modifier =
  focusRequester(focus.requester).onFocusChanged { focus.held = it.isFocused }

@Composable
private fun Progress(progress: String, modifier: Modifier = Modifier) {
  Text(
    progress,
    modifier,
    color = MaterialTheme.colorScheme.primary,
    style = MicropolisTheme.type.section,
  )
}

@Composable
private fun ProgressAndEnd(step: TutorialStep, onEnd: () -> Unit, endFocus: KeptFocus) {
  FlowRow(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Progress(step.progress, Modifier.padding(start = MicropolisTheme.spacing.xs))
    EndButton(step.end, onEnd, endFocus)
  }
}

@Composable
private fun EndButton(label: String, onEnd: () -> Unit, focus: KeptFocus) {
  TextButton(clicking(onEnd), Modifier.keeping(focus).buttonFocusRing(), shape = buttonShape()) {
    Text(label)
  }
}

/**
 * The card of a tutorial that is over: why ([sentence]), and a button ([close]) that calls
 * [onClose].
 */
@Composable
public fun TutorialEndContent(title: String, sentence: String, close: String, onClose: () -> Unit) {
  CardBody(
    0,
    low = false,
    "tutorial.end",
    header = { Title(title) },
    footer = {
      Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
        Button(clicking(onClose), Modifier.buttonFocusRing(), shape = buttonShape()) { Text(close) }
      }
    },
  ) {
    Text(sentence, style = MicropolisTheme.type.body)
  }
}

// the header and the text are one node for screen readers, which [tag] marks
@Composable
private fun CardBody(
  number: Int,
  low: Boolean,
  tag: String,
  header: @Composable () -> Unit,
  footer: @Composable () -> Unit,
  text: @Composable ColumnScope.() -> Unit,
) {
  val spacing = MicropolisTheme.spacing
  val scroll = remember(number) { ScrollState(0) }
  // less at the bottom, where the buttons bring their room for touch; a low card needs none above
  // and
  // below, because its rows of buttons there bring theirs
  val padding =
    if (low) PaddingValues(horizontal = spacing.xs)
    else PaddingValues(spacing.m, spacing.m, spacing.m, spacing.s)
  Column(Modifier.padding(padding), Arrangement.spacedBy(if (low) 0.dp else spacing.s)) {
    Column(
      Modifier.weight(1f, fill = false).testTag(tag).semantics(mergeDescendants = true) {
        liveRegion = LiveRegionMode.Polite
      },
      Arrangement.spacedBy(spacing.xs),
    ) {
      header()
      Box(Modifier.weight(1f, fill = false)) {
        Column(
          Modifier.padding(start = if (low) spacing.xs else 0.dp, end = spacing.s)
            .verticalScroll(scroll)
            .testTag("tutorial.text"),
          Arrangement.spacedBy(spacing.xs),
          content = text,
        )
        if (scroll.canScrollForward || scroll.canScrollBackward) {
          FormScrollbar(scroll, Modifier.matchParentSize(), Alignment.CenterEnd)
        }
      }
    }
    footer()
  }
}

@Composable
private fun StepButtons(
  step: TutorialStep,
  actions: TutorialStepActions,
  forwardFocus: FocusRequester,
  endFocus: KeptFocus?,
) {
  val spacing = MicropolisTheme.spacing
  // a low card has the way to end the lesson beside the number of the step
  val low = endFocus == null
  FlowRow(
    Modifier.fillMaxWidth(),
    // wrapped rows need no gap of their own, the room for touch around each button parts them
    horizontalArrangement = Arrangement.spacedBy(if (low) 0.dp else spacing.s, Alignment.End),
  ) {
    if (endFocus != null) {
      EndButton(step.end, actions.onEnd, endFocus)
    }
    OutlinedButton(
      clicking {
        // the button for the way back may be gone after it, and the focus would be lost with it
        forwardFocus.requestFocus()
        actions.onBack?.invoke()
      },
      Modifier.buttonFocusRing(),
      enabled = actions.onBack != null,
      shape = buttonShape(),
      contentPadding = buttonPadding(),
    ) {
      Text(step.back)
    }
    ForwardButton(step, actions.onForward, Modifier.focusRequester(forwardFocus))
  }
}

// narrower than the default, so that the two buttons keep one row with long labels
@Composable
private fun buttonPadding() =
  PaddingValues(horizontal = MicropolisTheme.spacing.m, vertical = MicropolisTheme.spacing.xs)

// one button that changes its look, so that it keeps the focus when the step is done
@Composable
private fun ForwardButton(step: TutorialStep, onClick: () -> Unit, modifier: Modifier) {
  val done = step.done != null
  Button(
    clicking(onClick),
    modifier.buttonFocusRing(),
    shape = buttonShape(),
    contentPadding = buttonPadding(),
    colors = if (done) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
    border = if (done) null else ButtonDefaults.outlinedButtonBorder(enabled = true),
  ) {
    Text(step.forward)
  }
}

@Composable private fun buttonShape() = MicropolisTheme.shapes.button

@Composable
private fun Title(title: String) {
  Text(
    title,
    Modifier.semantics { heading() },
    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
  )
}

@Composable
private fun Done(text: String) {
  Row(
    Modifier.padding(bottom = MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CheckMark()
    Text(text, style = MicropolisTheme.type.body.copy(fontWeight = FontWeight.SemiBold))
  }
}

// a tick on a disc; the words beside it say the same
@Composable
private fun CheckMark() {
  val scheme = MaterialTheme.colorScheme
  Canvas(Modifier.size(MicropolisTheme.sizes.icon)) {
    drawCircle(scheme.primary)
    val tick =
      Path().apply {
        moveTo(size.width * 0.27f, size.height * 0.52f)
        lineTo(size.width * 0.43f, size.height * 0.68f)
        lineTo(size.width * 0.74f, size.height * 0.34f)
      }
    drawPath(tick, scheme.onPrimary, style = Stroke(size.width * 0.12f, cap = StrokeCap.Round))
  }
}
