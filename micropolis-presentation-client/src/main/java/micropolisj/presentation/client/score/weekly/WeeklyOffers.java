package micropolisj.presentation.client.score.weekly;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.score.keeping.KeptScores;

/** Makes the offer of the map of the week for each "new city" window that opens. */
@RequiredArgsConstructor
public final class WeeklyOffers {

  /** Tells the week, in UTC. */
  private final Clock clock;

  /** The results of the player. */
  private final KeptScores scores;

  /** The thread of the user interface. */
  private final Executor ui;

  /**
   * The offer of a window that opens now.
   *
   * @param cities creates the empty city to found
   * @param onPlay plays the founded city under its generated name
   * @param ids gives the ids of the runs
   */
  public WeeklyOffer openNow(
      Supplier<City> cities, BiConsumer<City, String> onPlay, LongSupplier ids) {
    return new WeeklyOffer(
        clock.instant().atOffset(ZoneOffset.UTC).toLocalDate(),
        new WeeklyCities(cities, onPlay, ids),
        scores,
        ui);
  }
}
