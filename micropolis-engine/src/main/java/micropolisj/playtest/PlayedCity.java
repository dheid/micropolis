package micropolisj.playtest;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.answer.CityReport;
import micropolisj.playtest.answer.DrainedEvents;
import micropolisj.playtest.answer.ReportedCity;
import micropolisj.playtest.answer.ShortStatus;
import micropolisj.playtest.answer.StatusReport;
import micropolisj.playtest.check.InspectedCity;
import micropolisj.playtest.check.Inspector;
import micropolisj.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** The city of the session and what the answers about it remember. */
final class PlayedCity {

  @Getter(AccessLevel.PACKAGE)
  private final EventLog events = new EventLog();

  @Getter(AccessLevel.PACKAGE)
  private final ShortStatus shortStatus = new ShortStatus();

  private @Nullable Micropolis city;
  private @Nullable PlayedParts parts;

  @Getter(AccessLevel.PACKAGE)
  private long seed;

  boolean isPlaying() {
    return city != null;
  }

  PlayedParts current() throws CommandException {
    if (parts == null) {
      throw noCity();
    }
    return parts;
  }

  /** The played city as a whole, to save it and to take pictures of it. */
  Micropolis wholeCity() throws CommandException {
    if (city == null) {
      throw noCity();
    }
    return city;
  }

  private static CommandException noCity() {
    return new CommandException("no city yet, start with new or load");
  }

  /** Looks at the city, if there is one. */
  void inspect(Inspector inspector) {
    if (parts != null) {
      inspector.inspect(parts.inspected());
    }
  }

  /** The simulation time of the city, 0 without one. */
  int week() {
    return parts == null ? 0 : parts.simulation().time().getCityTime();
  }

  /** Makes the given city the one being played and returns its short status. */
  ActionOutcome play(Micropolis next, long chosenSeed) {
    events.drain();
    events.forgetHistory();
    seed = chosenSeed;
    next.getCityEvents().subscribe(events);
    city = next;
    PlayedParts played = partsOf(next);
    parts = played;
    shortStatus.reset();
    return new ActionOutcome(null, shortStatus.changes(played.reported()), null, null);
  }

  /** The result of an action on the city: its changes and events. */
  ActionOutcome outcome(@Nullable String outcome, PlayedParts on) {
    DrainedEvents drained = events.drain();
    return new ActionOutcome(
        outcome, shortStatus.changes(on.reported()), drained.events(), drained.moreEvents());
  }

  /** The full state, null without a city. */
  @Nullable StatusReport summary() {
    return parts == null ? null : CityReport.status(parts.reported());
  }

  private static PlayedParts partsOf(Micropolis city) {
    return new PlayedParts(
        city.getCityMap(),
        city.getToolTarget(),
        city.getZoneQuery(),
        city.getSettings(),
        city.getBudget(),
        city.getDisasters(),
        city.getSimulation(),
        new ReportedCity(
            city.getSimulation()::time,
            city.getSettings()::getOptions,
            city.getBudget(),
            city::generateBudget,
            city::getCityPopulation,
            city.getDemand(),
            city.getEvaluation(),
            city.getCensus(),
            city.getCityMap()),
        new InspectedCity(
            city.getSimulation()::time,
            city.getBudget(),
            city::getCityPopulation,
            city.getCensus(),
            city.getCityMap(),
            () -> CityStorage.toBytes(city)));
  }
}
