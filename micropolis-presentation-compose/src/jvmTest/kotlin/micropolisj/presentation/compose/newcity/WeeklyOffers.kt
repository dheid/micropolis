package micropolisj.presentation.compose.newcity

import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.Random
import java.util.concurrent.Executor
import micropolisj.gameplay.City
import micropolisj.presentation.client.score.accepting.ChallengeOffer
import micropolisj.presentation.client.score.accepting.FixedMapOffers
import micropolisj.presentation.client.score.keeping.KeptScores
import micropolisj.presentation.client.score.weekly.WeeklyOffer
import micropolisj.presentation.client.score.weekly.WeeklyOffers

/**
 * The map of the third week of 2027, for a player without results, founded in a city of [cities]
 * and played by [onPlay].
 */
internal fun weeklyOffer(
  cities: () -> City = { City(Random(1)) },
  onPlay: () -> Unit = {},
): WeeklyOffer {
  val clock = Clock.fixed(Instant.parse("2027-01-20T10:00:00Z"), ZoneOffset.UTC)
  val now = Executor(Runnable::run)
  return WeeklyOffers(clock, KeptScores(Path.of("build/no-scores"), clock, now), now)
    .openNow(cities, { _, _ -> onPlay() }, { 1L })
}

/** A challenge for a player without results, played by [onPlay]. */
internal fun challengeOffer(
  cities: () -> City = { City(Random(1)) },
  onPlay: () -> Unit = {},
): ChallengeOffer {
  val clock = Clock.fixed(Instant.parse("2027-01-20T10:00:00Z"), ZoneOffset.UTC)
  val now = Executor(Runnable::run)
  return FixedMapOffers(clock, KeptScores(Path.of("build/no-scores"), clock, now), now)
    .challenge(cities, { _, _ -> onPlay() }, { 1L })
}
