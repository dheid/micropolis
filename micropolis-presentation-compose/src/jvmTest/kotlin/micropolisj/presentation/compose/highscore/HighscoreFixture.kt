package micropolisj.presentation.compose.highscore

import java.time.LocalDate
import java.util.Optional
import java.util.concurrent.CompletableFuture
import micropolisj.gameplay.run.RunAid
import micropolisj.gameplay.run.RunStart
import micropolisj.gameplay.run.RunState
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.LocalScores
import micropolisj.presentation.client.score.RunFacts
import micropolisj.presentation.client.score.ScoreBoard
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.listing.HighscoreModel
import micropolisj.presentation.client.score.listing.ResultRemoval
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

/** The removal of a player who keeps every result. */
internal val KEEPS = ResultRemoval { CompletableFuture.completedStage(false) }

/** A result of which everything is known. */
internal fun told(
  run: Long,
  value: Int,
  course: List<Int>,
  aids: Set<RunAid> = emptySet(),
): ScoreEntry =
  ScoreEntry(
    run,
    board(ScoreCategory.AFTER_10_YEARS),
    value,
    LocalDate.of(2026, 12, 25),
    "City $run",
    course,
    null,
    RunFacts(12_000, 640, 55, 3000, 0, 7, 2, true, "TRAFFIC", aids, "3.11.0"),
  )

/** Twelve results of one board, of which the last but one is of the city being played. */
internal fun manyResults(): Array<ScoreEntry> =
  Array(12) { index ->
    val run = if (index == 10) OWN_RUN else 100L + index
    result(board(ScoreCategory.AFTER_10_YEARS), run, 2000 - index * 100)
  }
