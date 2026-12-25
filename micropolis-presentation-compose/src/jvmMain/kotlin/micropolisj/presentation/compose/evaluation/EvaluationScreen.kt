package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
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
import micropolisj.presentation.client.bestcity.BestCityRow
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
 * The evaluation of the city of [model], compactly: the public opinion with the yes votes as a bar
 * and the worst problems with small bars, and the statistics as labels on the left and values on
 * the right; the score is in the header of the panel ([EvaluationScore]). It reads the evaluation
 * again whenever [events] reports a change, and lets go of the listener when it leaves the
 * composition.
 */
@Composable
internal fun EvaluationScreen(
  model: EvaluationModel,
  events: CityEventSource,
  measures: ShownMeasures? = null,
  bestCity: BestCityRow? = null,
) {
  val reading by rememberReading(model, events)
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    measures?.let { YourMeasures(it) }
    bestCity?.let { BestCityLine(it) }
    Heading(guiText("public-opinion"))
    Text(guiText("public-opinion-1"))
    OpinionBar(reading.yesShare, reading.hasOpinion)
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
    reading.scoreLoss?.let { Text(it, style = MicropolisTheme.type.caption) }
    reading.hint?.let { Text(it) }
    Heading(guiText("statistics-head"))
    Entry(guiText("stats-population"), reading.population)
    Entry(guiText("stats-net-migration"), reading.migration)
    Entry(guiText("stats-assessed-value"), reading.assessedValue)
    Entry(guiText("stats-category"), reading.cityClass)
    reading.trips?.let { TripsEntry(it) }
  }
}

/**
 * The city score of [model] and its annual change, as the mockup puts them in the header of the
 * evaluation, so that they show while the evaluation is folded too.
 */
@Composable
internal fun EvaluationScore(model: EvaluationModel, events: CityEventSource) {
  val reading by rememberReading(model, events)
  val head = guiText("city-score-head")
  val change = guiText("city-score-change")
  Row(
    Modifier.clearAndSetSemantics {
      contentDescription = "$head ${reading.score}, $change ${reading.scoreChange}"
    },
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(guiText("evaluation.score"), style = MicropolisTheme.type.caption)
    Text(reading.score, style = MicropolisTheme.type.value, fontWeight = FontWeight.SemiBold)
    Text(reading.scoreChange, style = MicropolisTheme.type.caption)
  }
}

@Composable
private fun rememberReading(
  model: EvaluationModel,
  events: CityEventSource,
): State<EvaluationReading> =
  rememberModelState(model, { EvaluationReading.of(it) }) { _, changed ->
    val listener = RedrawOnEvaluation(changed)
    events.subscribe(listener)
    val detach: () -> Unit = { events.unsubscribe(listener) }
    detach
  }

/** The line of the share of the trips that arrive, read out with label, value and change. */
@Composable
private fun TripsEntry(trips: TripsReading) {
  val label = guiText("stats-trips")
  val changeLabel = guiText("city-score-change")
  val description =
    trips.change?.let { "$label ${trips.value}, $changeLabel $it" } ?: "$label ${trips.value}"
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
      contentDescription = description
    },
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(label, Modifier.weight(1f), style = MicropolisTheme.type.caption)
    Text(trips.value, style = MicropolisTheme.type.value)
    trips.change?.let { Text(it, style = MicropolisTheme.type.caption) }
  }
}

@Composable
internal fun Heading(text: String) {
  // a level below the header of the section: small capitals, read out as written
  Text(
    text.uppercase(LocalGuiLocale.current),
    Modifier.padding(top = MicropolisTheme.spacing.xs).clearAndSetSemantics {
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
  val hasOpinion: Boolean,
  val no: String,
  val problems: List<ProblemRow>,
  val scoreLoss: String?,
  val hint: String?,
  val population: String,
  val migration: String,
  val assessedValue: String,
  val cityClass: String,
  val score: String,
  val scoreChange: String,
  val trips: TripsReading?,
) {
  companion object {
    fun of(model: EvaluationModel): EvaluationReading =
      EvaluationReading(
        yes = model.yesText,
        yesShare = model.yesShare,
        hasOpinion = model.hasOpinion(),
        no = model.noText,
        problems = model.problems,
        scoreLoss = model.scoreLossText.orElse(null),
        hint = model.hint.orElse(null),
        population = model.populationText,
        migration = model.migrationText,
        assessedValue = model.assessedValueText,
        cityClass = model.cityClassText,
        score = model.scoreText,
        scoreChange = model.scoreChangeText,
        trips =
          model.tripsText.map { TripsReading(it, model.tripsChangeText.orElse(null)) }.orElse(null),
      )
  }
}

/** The share of the trips that arrive and its change against the evaluation before, if known. */
private data class TripsReading(val value: String, val change: String?)

/** Tells the table to read the evaluation again. */
private class RedrawOnEvaluation(private val changed: () -> Unit) : CityListener {
  override fun evaluationChanged() = changed()

  override fun cityMessage(message: MicropolisMessage, loc: CityLocation?) = Unit

  override fun citySound(sound: Sound, loc: CityLocation) = Unit

  override fun fundsChanged() = Unit

  // the words about the housing problem follow a rule
  override fun optionsChanged() = changed()
}
