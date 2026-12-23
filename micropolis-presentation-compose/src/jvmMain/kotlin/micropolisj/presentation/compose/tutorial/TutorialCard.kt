package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.tutorial.LessonMove
import micropolisj.presentation.client.tutorial.ShownStep
import micropolisj.presentation.client.tutorial.Tutorial
import micropolisj.presentation.client.tutorial.TutorialEnd
import micropolisj.presentation.compose.ThemeValues
import micropolisj.presentation.compose.focus.KeyboardFocusIndication
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.DEFAULT_SPACING

private val CARD_WIDTH = 400.dp
private val CARD_SHAPE = RoundedCornerShape(12.dp)
private val CARD_ELEVATION = 6.dp

/** What the card shows of [tutorial]: the current step, or how the last lesson ended. */
internal data class TutorialShown(val step: ShownStep?, val end: TutorialEnd?)

/** The state of [tutorial], kept up to date while the composable is in the composition. */
@Composable
internal fun rememberTutorial(tutorial: Tutorial) =
  rememberModelState(
    tutorial,
    read = { TutorialShown(it.step.orElse(null), it.end.orElse(null)) },
    attach = { source, changed ->
      val detach = source.subscribe { changed() }
      return@rememberModelState { detach.run() }
    },
  )

/**
 * The current step of [tutorial] as a card to lay over the map, or why its last lesson ended by
 * itself; nothing otherwise. The words of the lessons come from [lessonText]; [onClosed] runs when
 * the card goes, so that the focus can return to the map. [onGoOn] runs after Next to a step that
 * is still open, where the player acts on the map next; otherwise the button would leave the focus
 * in its place, which is then Skip Step, and a second Enter would pass over the step.
 */
@Composable
public fun TutorialCard(
  tutorial: Tutorial,
  theme: () -> InterfaceTheme,
  modifier: Modifier = Modifier,
  lessonText: @Composable (String) -> String = { guiText(it) },
  onClosed: () -> Unit = {},
  onGoOn: () -> Unit = {},
) {
  val shown by rememberTutorial(tutorial)
  val step = shown.step
  val endKey = shown.end?.textKey()?.orElse(null)
  if (step == null && endKey == null) {
    return
  }
  val closed by rememberUpdatedState(onClosed)
  val goOn by rememberUpdatedState(onGoOn)
  DisposableEffect(Unit) { onDispose { closed() } }
  ThemeValues(theme()) {
    Surface(
      modifier.padding(DEFAULT_SPACING.s).widthIn(max = CARD_WIDTH).testTag("tutorial.card"),
      shape = CARD_SHAPE,
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      shadowElevation = CARD_ELEVATION,
    ) {
      KeyboardFocusIndication {
        if (step != null) {
          Step(tutorial, step, lessonText) { goOn() }
        } else if (endKey != null) {
          TutorialEndContent(
            guiText("tutorial.title"),
            guiText(endKey),
            guiText("tutorial.panel.close"),
            tutorial::closeEnd,
          )
        }
      }
    }
  }
}

@Composable
private fun Step(
  tutorial: Tutorial,
  step: ShownStep,
  lessonText: @Composable (String) -> String,
  onGoOn: () -> Unit,
) {
  val forward = step.forward()
  TutorialContent(
    TutorialStep(
      step.number(),
      guiText("tutorial.panel.step", step.number(), step.total()),
      lessonText(step.step().titleKey()),
      lessonText(step.textKey()),
      if (step.completed()) guiText("tutorial.panel.done") else null,
      guiText("tutorial.panel.back"),
      guiText(if (forward == LessonMove.NEXT) "tutorial.panel.next" else "tutorial.panel.skip"),
      guiText("tutorial.panel.end"),
    ),
    TutorialStepActions(
      if (step.canGoBack()) ({ tutorial.move(LessonMove.BACK) }) else null,
      {
        tutorial.move(forward)
        // a step that is done already keeps the focus on Next
        if (forward == LessonMove.NEXT && !tutorial.step.map { it.completed() }.orElse(false)) {
          onGoOn()
        }
      },
      tutorial::stop,
    ),
  )
}
