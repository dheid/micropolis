package micropolisj.presentation.playtest.answer;

import java.util.Objects;
import micropolisj.gameplay.CensusCounter;
import org.jspecify.annotations.Nullable;

/** The few facts every answer is about, each reported only when it changed. */
public final class ShortStatus {

  private @Nullable StatusChanges reported;

  /** Forgets what was reported, for another city. */
  public void reset() {
    reported = null;
  }

  public StatusChanges changes(ReportedCity city) {
    StatusChanges current =
        new StatusChanges(
            CityReport.date(city.time().get()),
            city.budget().getTotalFunds(),
            city.population().getAsInt(),
            CityReport.demand(city),
            CityReport.demandBrakes(city),
            CityReport.problems(city),
            city.census().get(CensusCounter.UNPOWERED_ZONE),
            city.scenario().get().orElse(null));
    StatusChanges previous = reported;
    reported = current;
    return previous == null
        ? current
        : new StatusChanges(
            changed(previous.date(), current.date()),
            changed(previous.funds(), current.funds()),
            changed(previous.population(), current.population()),
            changed(previous.demand(), current.demand()),
            changed(previous.demandBrakes(), current.demandBrakes()),
            changed(previous.problems(), current.problems()),
            changed(previous.unpowered(), current.unpowered()),
            changed(previous.scenario(), current.scenario()));
  }

  private static <T> @Nullable T changed(@Nullable T previous, @Nullable T current) {
    return Objects.equals(previous, current) ? null : current;
  }
}
