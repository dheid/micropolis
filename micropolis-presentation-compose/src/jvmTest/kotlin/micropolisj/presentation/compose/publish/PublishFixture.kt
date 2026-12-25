package micropolisj.presentation.compose.publish

import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Optional
import java.util.Random
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import micropolisj.gameplay.replay.RunRecord
import micropolisj.gameplay.run.RunStart
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.score.RunFacts
import micropolisj.presentation.client.score.ScoreBoard
import micropolisj.presentation.client.score.ScoreCategory
import micropolisj.presentation.client.score.ScoreEntry
import micropolisj.presentation.client.score.keeping.KeptScores
import micropolisj.presentation.client.score.online.Platform
import micropolisj.presentation.client.score.profile.ScoreProfile
import micropolisj.presentation.client.score.publishing.CheckState
import micropolisj.presentation.client.score.publishing.RunCheck
import micropolisj.presentation.client.score.publishing.ScoreParcel
import micropolisj.presentation.client.score.publishing.ScoreService
import micropolisj.presentation.client.score.publishing.Sender
import micropolisj.presentation.client.score.publishing.ServerAnswer
import micropolisj.presentation.client.score.sharing.PublishModel
import micropolisj.presentation.client.score.sharing.SharedResults
import micropolisj.presentation.client.setting.FakePreferenceStore

/** A server that keeps what it was sent and answers when the test says. */
internal class HeldServer : ScoreService {

  val sent = mutableListOf<ScoreParcel>()

  val answer = CompletableFuture<ServerAnswer>()

  override fun submit(parcel: ScoreParcel): CompletionStage<ServerAnswer> {
    sent.add(parcel)
    return answer
  }

  override fun delete(id: String, deletionKey: String): CompletionStage<ServerAnswer> =
    CompletableFuture.completedStage(ServerAnswer.TAKEN)

  override fun status(id: String): CompletionStage<RunCheck> =
    CompletableFuture.completedStage(RunCheck(CheckState.BEING_CHECKED, null))
}

/** The dialog's model for a result of a player with a list in [folder]. */
internal fun publishing(folder: Path, server: HeldServer): PublishModel {
  val clock = Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), ZoneOffset.UTC)
  val preferences = FakePreferenceStore()
  preferences.store("score.name", "3-4-4821")
  val profile = ScoreProfile(preferences, Random(1))
  val scores = KeptScores(folder, clock, Runnable::run)
  val entry =
    ScoreEntry(
      1,
      ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, false),
      1554,
      LocalDate.of(2026, 12, 25),
      "Springfield",
      listOf(1554),
      null,
      RunFacts(2000, 500, 60, 100, 0, 7, 1, true, null, emptySet(), "3.1.0"),
    )
  scores.add(entry)
  scores.records.keep(
    entry,
    Optional.of(
      RunRecord(
        RunStart.NEW_MAP,
        null,
        5,
        1,
        1,
        GameMode.MODERN,
        GameMode.MODERN.startingRules().toSet(),
        emptyList(),
        100,
      )
    ),
    emptyList(),
  )
  return SharedResults.create(
      scores,
      server,
      profile,
      Sender(profile, "3.1.0", Platform.DESKTOP),
      clock,
      Runnable::run,
    )
    .publishing(entry)
}
