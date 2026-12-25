package micropolisj.presentation.client.score.accepting;

import java.time.Clock;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.weekly.WeeklyOffer;
import micropolisj.presentation.client.score.weekly.WeeklyOffers;

/** Makes the offers of each "new city" window that are played on a map of their own. */
@RequiredArgsConstructor
public final class FixedMapOffers {

  /** Tells the week, in UTC. */
  private final Clock clock;

  /** The results and the targets of the player. */
  private final KeptScores scores;

  /** The thread of the user interface. */
  private final Executor ui;

  /** The map of the week of a window that opens now, as {@link WeeklyOffers} makes it. */
  public WeeklyOffer weekly(
      Supplier<City> cities, BiConsumer<City, String> onPlay, LongSupplier ids) {
    return new WeeklyOffers(clock, scores, ui).openNow(cities, onPlay, ids);
  }

  /** The challenges of a window; the parameters are those of {@link #weekly}. */
  public ChallengeOffer challenge(
      Supplier<City> cities, BiConsumer<City, String> onPlay, LongSupplier ids) {
    Consumer<ChallengeTarget> keep =
        target ->
            scores.whenRead(
                list -> {
                  list.getChallenges().keep(target);
                  scores.save();
                },
                ui);
    return new ChallengeOffer(new ChallengeCities(cities, onPlay, ids, keep));
  }
}
