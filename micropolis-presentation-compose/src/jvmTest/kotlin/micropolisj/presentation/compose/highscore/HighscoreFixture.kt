package micropolisj.presentation.compose.highscore

import java.time.LocalDate
import java.util.Optional
import micropolisj.gameplay.run.RunStart
import micropolisj.gameplay.run.RunState
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.ScoreBoard
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.RunningCity

/** The run of the city being played in these tests. */
internal const val OWN_RUN = 5L

internal fun board(category: ScoreCategory, subject: String = ""): ScoreBoard =
  ScoreBoard(category, subject, GameMode.MODERN, 1, false)

internal fun result(
  board: ScoreBoard,
  run: Long,
  value: Int,
  city: String = "City $run",
): ScoreEntry = ScoreEntry(run, board, value, LocalDate.of(2026, 12, 25), city, emptyList())

internal fun runningCity(): RunningCity =
  RunningCity(
    Optional.of(
      RunState(OWN_RUN, RunStart.NEW_MAP, 1, 0, 1, GameMode.MODERN, emptySet(), emptyList())
    ),
    Optional.empty(),
  )

/** The model of the window for a list of these results. */
internal fun highscores(
  vararg results: ScoreEntry,
  city: RunningCity = runningCity(),
): HighscoreModel {
  val scores = LocalScores()
  results.forEach(scores::add)
  return HighscoreModel(city, Optional.empty()).also { it.show(scores) }
}

/** Twelve results of one board, of which the last but one is of the city being played. */
internal fun manyResults(): Array<ScoreEntry> =
  Array(12) { index ->
    val run = if (index == 10) OWN_RUN else 100L + index
    result(board(ScoreCategory.AFTER_10_YEARS), run, 2000 - index * 100)
  }
