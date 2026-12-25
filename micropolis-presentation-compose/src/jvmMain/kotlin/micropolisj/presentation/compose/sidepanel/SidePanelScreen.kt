package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.scenario.ScenarioCardBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.chronicle.ChronicleCount
import micropolisj.presentation.compose.chronicle.ChronicleScreen
import micropolisj.presentation.compose.evaluation.EvaluationScore
import micropolisj.presentation.compose.evaluation.EvaluationScreen
import micropolisj.presentation.compose.goal.GoalList
import micropolisj.presentation.compose.goal.rememberGoalRows
import micropolisj.presentation.compose.messages.MessagesScreen
import micropolisj.presentation.compose.minimap.MiniMapGroups
import micropolisj.presentation.compose.minimap.MiniMapScreen
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

private val CARD_SHAPE = RoundedCornerShape(10.dp)

// how long the evaluation stays marked after the demand gauge called for it
private const val POINTED_AT_MILLIS = 1_500L

/**
 * The side panel: cards on the panel color with the mini map on top, below it the messages, the
 * evaluation under them, then the goal of a running scenario or the goals the player chose, if any,
 * and the chronicle of the city at the bottom. A message that happened somewhere leads there
 * through [shower]. Each card folds away with its [SectionHeader]; [state] keeps which are folded.
 * The panel scrolls as a whole when the window has no room for all of it, so that nothing is cut.
 */
@Composable
internal fun SidePanelScreen(
  state: SidePanelState,
  miniMap: MiniMapModel,
  messages: MessageLog,
  evaluation: ShownCity?,
  shower: PlaceShower,
  graphics: GraphicsSet = GraphicsSet.classic(),
  smoothOverlay: Boolean = false,
  miniMapLook: MiniMapLook? = null,
) {
  val view by rememberModelState(state, read = { it.view() }, attach = ::listenTo)
  val scroll = rememberScrollState()
  val evaluationPlace = remember { BringIntoViewRequester() }
  val miniMapPlace = remember { BringIntoViewRequester() }
  var pointedAt by remember { mutableStateOf(false) }
  // the demand gauge calls for the evaluation: the panel shows it and marks it for a moment, so
  // that the click has a visible answer even when the evaluation is open already
  LaunchedEffect(view.evaluationCalls) {
    if (view.evaluationCalls > 0) {
      evaluationPlace.bringIntoView()
      pointedAt = true
      delay(POINTED_AT_MILLIS)
      pointedAt = false
    }
  }
  // a map chosen in the menu shows in the small map, which may be scrolled away
  LaunchedEffect(view.miniMapCalls) {
    if (view.miniMapCalls > 0) {
      miniMapPlace.bringIntoView()
    }
  }
  Box(Modifier.fillMaxSize()) {
    Column(
      Modifier.fillMaxSize()
        .testTag("side.scroll")
        .verticalScroll(scroll)
        .padding(MicropolisTheme.spacing.s),
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    ) {
      Card(Modifier.bringIntoViewRequester(miniMapPlace)) {
        SectionHeader("side.mini_map", view.miniMapFolded, state::toggleMiniMap) {
          if (!view.miniMapFolded) {
            MiniMapGroups(miniMap)
          }
        }
        if (!view.miniMapFolded) {
          MiniMapScreen(miniMap, graphics, smoothOverlay = smoothOverlay, look = miniMapLook)
        }
      }
      Card {
        SectionHeader("side.messages", view.messagesFolded, onClick = state::toggleMessages)
        if (!view.messagesFolded) {
          MessagesScreen(messages) { shower.show(it.message(), it.place()) }
        }
      }
      Card(Modifier.bringIntoViewRequester(evaluationPlace), pointedAt) {
        SectionHeader("side.evaluation", view.evaluationFolded, state::toggleEvaluation) {
          evaluation?.let { EvaluationScore(it.model, it.events) }
        }
        if (!view.evaluationFolded) {
          evaluation?.let { EvaluationScreen(it.model, it.events, it.measures, it.bestCity) }
        }
      }
      evaluation?.scenario?.let { ScenarioGoalCard(it) }
      evaluation?.goals?.let { GoalsCard(it, view.goalsFolded, state::toggleGoals) }
      evaluation?.chronicle?.let { chronicle ->
        Card {
          SectionHeader("side.chronicle", view.chronicleFolded, state::toggleChronicle) {
            ChronicleCount(chronicle, evaluation.events)
          }
          if (!view.chronicleFolded) {
            ChronicleScreen(chronicle, evaluation.events, evaluation.model.housingWording)
          }
        }
      }
    }
    VerticalScrollbar(
      rememberScrollbarAdapter(scroll),
      Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
    )
  }
}

/** The goal of the running scenario; free play has no card. */
@Composable
private fun ScenarioGoalCard(board: ScenarioCardBoard) {
  val shown by
    rememberModelState(
      board,
      read = { it.row().orElse(null) to it.display.isFolded },
      attach = ::listenTo,
    )
  val (row, folded) = shown
  if (row != null) {
    Card {
      SectionHeader("side.scenario", folded, board.display::toggleFold)
      if (!folded) {
        ScenarioGoalContent(row)
      }
    }
  }
}

/** The goals of the city; a city without any has no card, so that nothing asks for one. */
@Composable
private fun GoalsCard(goals: GoalBoard, folded: Boolean, onFold: () -> Unit) {
  val rows by rememberGoalRows(goals)
  if (rows.isNotEmpty()) {
    Card {
      SectionHeader("side.goals", folded, onFold)
      if (!folded) {
        GoalList(rows)
      }
    }
  }
}

/** A part of the panel on a card of its own, outlined in the accent color while [pointedAt]. */
@Composable
private fun Card(
  modifier: Modifier = Modifier,
  pointedAt: Boolean = false,
  content: @Composable ColumnScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val outline =
    if (pointedAt) BorderStroke(MicropolisTheme.sizes.focusRing, scheme.primary)
    else BorderStroke(MicropolisTheme.sizes.divider, scheme.outlineVariant)
  Column(
    modifier
      .fillMaxWidth()
      .background(scheme.surfaceContainerLowest, CARD_SHAPE)
      .border(outline, CARD_SHAPE)
      .padding(MicropolisTheme.spacing.s),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    content = content,
  )
}

private fun listenTo(board: ScenarioCardBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}

private fun listenTo(state: SidePanelState, changed: () -> Unit): () -> Unit {
  val detach = state.subscribe { changed() }
  return { detach.run() }
}
