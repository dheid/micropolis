package micropolisj.playtest;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.Micropolis;
import micropolisj.playtest.answer.ActionOutcome;
import micropolisj.playtest.answer.CityReport;
import micropolisj.playtest.answer.DrainedEvents;
import micropolisj.playtest.answer.ShortStatus;
import micropolisj.playtest.answer.StatusReport;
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

  @Getter(AccessLevel.PACKAGE)
  private long seed;

  boolean isPlaying() {
    return city != null;
  }

  Micropolis current() throws CommandException {
    if (city == null) {
      throw new CommandException("no city yet, start with new or load");
    }
    return city;
  }

  /** Looks at the city, if there is one. */
  void inspect(Inspector inspector) {
    if (city != null) {
      inspector.inspect(city);
    }
  }

  /** The simulation time of the city, 0 without one. */
  int week() {
    return city == null ? 0 : city.getSimulation().time().getCityTime();
  }

  /** Makes the given city the one being played and returns its short status. */
  ActionOutcome play(Micropolis next, long chosenSeed) {
    events.drain();
    events.forgetHistory();
    seed = chosenSeed;
    next.getCityEvents().addListener(events);
    city = next;
    shortStatus.reset();
    return new ActionOutcome(null, shortStatus.changes(next), null, null);
  }

  /** The result of an action on the city: its changes and events. */
  ActionOutcome outcome(@Nullable String outcome, Micropolis on) {
    DrainedEvents drained = events.drain();
    return new ActionOutcome(
        outcome, shortStatus.changes(on), drained.events(), drained.moreEvents());
  }

  /** The full state, null without a city. */
  @Nullable StatusReport summary() {
    return city == null ? null : CityReport.status(city);
  }
}
