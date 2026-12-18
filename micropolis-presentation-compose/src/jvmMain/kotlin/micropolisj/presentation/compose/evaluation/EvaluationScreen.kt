package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.event.Sound
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.ProblemRow
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The problems that are named in the public opinion; the rest are left out, as on the Swing side.
 */
private const val SHOWN_PROBLEMS = 4

/**
 * The public opinion and the statistics of the city of [model] as one table: each label on the left
 * and its value on the right. It reads the evaluation again whenever [events] reports a change, and
 * lets go of the listener when it leaves the composition.
 */
@Composable
internal fun EvaluationScreen(model: EvaluationModel, events: CityEventSource) {
  val reading by
    rememberModelState(model, { EvaluationReading.of(it) }) { _, changed ->
      val listener = RedrawOnEvaluation(changed)
      events.subscribe(listener)
      val detach: () -> Unit = { events.unsubscribe(listener) }
      detach
    }
  Column(Modifier.fillMaxWidth()) {
    Heading(guiText("public-opinion"), MicropolisTheme.spacing.xs)
    Text(guiText("public-opinion-1"), Modifier.padding(top = MicropolisTheme.spacing.xs))
    Entry(guiText("public-opinion-yes"), reading.yes)
    Entry(guiText("public-opinion-no"), reading.no)
    Text(guiText("public-opinion-2"), Modifier.padding(top = MicropolisTheme.spacing.xs))
    if (reading.problems.isEmpty()) {
      Text(
        guiText("public-opinion-none"),
        Modifier.padding(MicropolisTheme.spacing.s),
        style = MicropolisTheme.type.caption,
      )
    }
    for (problem in reading.problems.take(SHOWN_PROBLEMS)) {
      Entry(problem.name(), problem.votesText())
    }
    Heading(guiText("statistics-head"), MicropolisTheme.spacing.m)
    Entry(guiText("stats-population"), reading.population)
    Entry(guiText("stats-net-migration"), reading.migration)
    Entry(guiText("stats-assessed-value"), reading.assessedValue)
    Entry(guiText("stats-category"), reading.cityClass)
    Entry(guiText("stats-game-level"), reading.gameLevel)
    Heading(guiText("city-score-head"), MicropolisTheme.spacing.m)
    Entry(guiText("city-score-current"), reading.score)
    Entry(guiText("city-score-change"), reading.scoreChange)
  }
}

@Composable
private fun Heading(text: String, top: Dp) {
  // a level below the header of the section: small capitals, read out as written
  Text(
    text.uppercase(LocalGuiLocale.current),
    Modifier.padding(top = top).clearAndSetSemantics {
      this.text = AnnotatedString(text)
      heading()
    },
    style = MicropolisTheme.type.caption,
  )
}

@Composable
private fun Entry(label: String, value: String) {
  Row(
    Modifier.fillMaxWidth().padding(top = MicropolisTheme.spacing.xs).semantics(
      mergeDescendants = true
    ) {},
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label)
    Text(value)
  }
}

/** The texts of the evaluation, read from [model] when they change. */
private data class EvaluationReading(
  val yes: String,
  val no: String,
  val problems: List<ProblemRow>,
  val population: String,
  val migration: String,
  val assessedValue: String,
  val cityClass: String,
  val gameLevel: String,
  val score: String,
  val scoreChange: String,
) {
  companion object {
    fun of(model: EvaluationModel): EvaluationReading =
      EvaluationReading(
        yes = model.yesText,
        no = model.noText,
        problems = model.problems,
        population = model.populationText,
        migration = model.migrationText,
        assessedValue = model.assessedValueText,
        cityClass = model.cityClassText,
        gameLevel = model.gameLevelText,
        score = model.scoreText,
        scoreChange = model.scoreChangeText,
      )
  }
}

/** Tells the table to read the evaluation again. */
private class RedrawOnEvaluation(private val changed: () -> Unit) : CityListener {
  override fun evaluationChanged() = changed()

  override fun cityMessage(message: MicropolisMessage, loc: CityLocation?) = Unit

  override fun citySound(sound: Sound, loc: CityLocation) = Unit

  override fun fundsChanged() = Unit

  override fun optionsChanged() = Unit
}
