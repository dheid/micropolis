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
import androidx.compose.ui.text.font.FontWeight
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
 * The evaluation of the city of [model], compactly: the city score with its annual change first,
 * then the public opinion with the yes votes as a bar and the worst problems with small bars, and
 * the statistics as labels on the left and values on the right. It reads the evaluation again
 * whenever [events] reports a change, and lets go of the listener when it leaves the composition.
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
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    Score(reading)
    Heading(guiText("public-opinion"))
    Text(guiText("public-opinion-1"))
    OpinionBar(reading.yesShare)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("${guiText("public-opinion-yes")} ${reading.yes}", style = MicropolisTheme.type.value)
      Text("${guiText("public-opinion-no")} ${reading.no}", style = MicropolisTheme.type.value)
    }
    Text(guiText("public-opinion-2"))
    if (reading.problems.isEmpty()) {
      Text(guiText("public-opinion-none"), style = MicropolisTheme.type.caption)
    }
    for (problem in reading.problems.take(SHOWN_PROBLEMS)) {
      ProblemEntry(problem)
    }
    Heading(guiText("statistics-head"))
    Entry(guiText("stats-population"), reading.population)
    Entry(guiText("stats-net-migration"), reading.migration)
    Entry(guiText("stats-assessed-value"), reading.assessedValue)
    Entry(guiText("stats-category"), reading.cityClass)
    Entry(guiText("stats-game-level"), reading.gameLevel)
    Entry(guiText("city-score-change"), reading.scoreChange)
  }
}

@Composable
private fun Score(reading: EvaluationReading) {
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(guiText("city-score-head"), Modifier.semantics { heading() })
    Text(reading.score, style = MicropolisTheme.type.value, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun Heading(text: String) {
  // a level below the header of the section: small capitals, read out as written
  Text(
    text.uppercase(LocalGuiLocale.current),
    Modifier.padding(top = MicropolisTheme.spacing.s).clearAndSetSemantics {
      this.text = AnnotatedString(text)
      heading()
    },
    style = MicropolisTheme.type.caption,
  )
}

@Composable
private fun Entry(label: String, value: String) {
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(label, Modifier.weight(1f), style = MicropolisTheme.type.caption)
    Text(value, style = MicropolisTheme.type.value)
  }
}

/** The texts of the evaluation, read from [model] when they change. */
private data class EvaluationReading(
  val yes: String,
  val yesShare: Int,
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
        yesShare = model.yesShare,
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
