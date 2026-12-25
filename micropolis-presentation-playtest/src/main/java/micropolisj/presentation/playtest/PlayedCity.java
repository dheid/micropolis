package micropolisj.presentation.playtest;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.answer.CityReport;
import micropolisj.presentation.playtest.answer.DrainedEvents;
import micropolisj.presentation.playtest.answer.ReportedCity;
import micropolisj.presentation.playtest.answer.ShortStatus;
import micropolisj.presentation.playtest.answer.StatusReport;
import micropolisj.presentation.playtest.check.InspectedCity;
import micropolisj.presentation.playtest.check.Inspector;
import micropolisj.presentation.playtest.gamescenario.ScenarioStatus;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.jspecify.annotations.Nullable;

/** The city of the session and what the answers about it remember. */
final class PlayedCity {

  @Getter(AccessLevel.PACKAGE)
  private final EventLog events = new EventLog();

  @Getter(AccessLevel.PACKAGE)
  private final ShortStatus shortStatus = new ShortStatus();

  private @Nullable City city;
  private @Nullable PlayedParts parts;

  @Getter(AccessLevel.PACKAGE)
  private long seed;

  /** Whether the city was founded on a terrain sketch. */
  @Getter(AccessLevel.PACKAGE)
  private boolean drawing;

  boolean isPlaying() {
    return city != null;
  }

  PlayedParts current() throws CommandException {
    if (parts == null) {
      throw noCity();
    }
    return parts;
  }

  /** The played city as a whole, to take pictures of it. */
  City wholeCity() throws CommandException {
    if (city == null) {
      throw noCity();
    }
    return city;
  }

  private static CommandException noCity() {
    return new CommandException("no city yet, start with new, load, terrain or scenario");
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
  ActionOutcome play(City next, long chosenSeed) {
    drawing = false;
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

  /** Plays a city founded on a terrain sketch. */
  ActionOutcome playDrawing(City next, long chosenSeed) {
    ActionOutcome outcome = play(next, chosenSeed);
    drawing = true;
    return outcome;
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

  private PlayedParts partsOf(City city) {
    return new PlayedParts(
        city.getCityMap(),
        city.getToolTarget(),
        city.getZoneQuery(),
        city.getSettings(),
        city.getBudget(),
        city.getDisasters(),
        city.getSimulation(),
        city.getStorage(),
        new ReportedCity(
            city.getSimulation()::time,
            city.getSettings()::getOptions,
            city.getBudget(),
            city.getBudgetNumbers(),
            city.getBudget()::getLoan,
            city.getPopulation(),
            city.getDemand(),
            city.getCensus().getPowerSupply(),
            city.getEvaluation(),
            city.getCensus(),
            city.getCityMap(),
            () ->
                ScenarioStatus.describe(
                    city.getEvaluation().getScenario().getProgress(), events.getJudgement()),
            city.getRun()::getState),
        new InspectedCity(
            city.getSimulation()::time,
            city.getBudget(),
            city.getPopulation(),
            city.getCensus(),
            city.getCityMap(),
            city.getStorage()::toBytes));
  }
}
