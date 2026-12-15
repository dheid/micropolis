package micropolisj.gameplay.scenario;

import static com.google.common.base.Preconditions.checkArgument;

import lombok.With;

/**
 * How far a scenario has come: the weeks until its event is over and the weeks until its city is
 * judged. Both count down once a week; a city file keeps them, so that a scenario saved halfway
 * continues where it stopped.
 *
 * <p>The event runs one week longer than its countdown, as {@code ScenarioDisaster} of the original
 * does, which ends the event only in the week after the counter has reached zero. The repeated
 * floods of Rio de Janeiro therefore come five times, not four.
 *
 * @param scenario the scenario being played
 * @param eventRunning whether the event still happens at all
 * @param eventWeeks weeks left of the event
 * @param deadlineWeeks weeks left until the city is judged, zero once it has been
 */
@With
public record ScenarioProgress(
    Scenario scenario, boolean eventRunning, int eventWeeks, int deadlineWeeks) {

  public ScenarioProgress {
    checkArgument(eventWeeks >= 0, "negative weeks of the event: %s", eventWeeks);
    checkArgument(deadlineWeeks >= 0, "negative weeks until the deadline: %s", deadlineWeeks);
  }

  /** Whether the city still has to be judged. */
  public boolean isAwaitingJudgement() {
    return deadlineWeeks > 0;
  }

  /** Whether the disaster of the scenario strikes in this week. */
  public boolean strikesNow() {
    return eventRunning && scenario.getEvent().strikesWith(eventWeeks);
  }

  /** This progress after a week of the event has passed; the last week ends the event. */
  public ScenarioProgress afterEventWeek() {
    return eventWeeks > 0 ? withEventWeeks(eventWeeks - 1) : withEventRunning(false);
  }

  /** This progress after a week towards the deadline has passed. */
  public ScenarioProgress afterDeadlineWeek() {
    return withDeadlineWeeks(deadlineWeeks - 1);
  }
}
