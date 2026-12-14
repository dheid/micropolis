package micropolisj.playtest.answer;

import java.util.Objects;
import micropolisj.engine.CensusCounter;
import micropolisj.engine.Micropolis;
import org.jspecify.annotations.Nullable;

/** The few facts every answer is about, each reported only when it changed. */
public final class ShortStatus {

  private @Nullable StatusChanges reported;

  /** Forgets what was reported, for another city. */
  public void reset() {
    reported = null;
  }

  public StatusChanges changes(Micropolis city) {
    StatusChanges current =
        new StatusChanges(
            CityReport.date(city.getSimulation().time()),
            city.getBudget().getTotalFunds(),
            city.getCityPopulation(),
            CityReport.demand(city),
            CityReport.problems(city),
            city.getCensus().get(CensusCounter.UNPOWERED_ZONE));
    StatusChanges previous = reported;
    reported = current;
    return previous == null
        ? current
        : new StatusChanges(
            changed(previous.date(), current.date()),
            changed(previous.funds(), current.funds()),
            changed(previous.population(), current.population()),
            changed(previous.demand(), current.demand()),
            changed(previous.problems(), current.problems()),
            changed(previous.unpowered(), current.unpowered()));
  }

  private static <T> @Nullable T changed(@Nullable T previous, @Nullable T current) {
    return Objects.equals(previous, current) ? null : current;
  }
}
