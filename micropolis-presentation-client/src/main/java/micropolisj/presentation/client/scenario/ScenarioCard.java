package micropolisj.presentation.client.scenario;

import micropolisj.gameplay.scenario.ScenarioGoal;

/**
 * What a card says about the running scenario.
 *
 * @param goal what the city must achieve
 * @param current where the city stands, in the unit of the goal: inhabitants, average traffic,
 *     average crime or score
 * @param target the threshold in the same unit, met only beyond it, see {@link #direction()}
 * @param met whether the city would win if it were judged today
 * @param monthsLeft months of four weeks until the city is judged, rounded up
 */
public record ScenarioCard(
    ScenarioGoal goal, int current, int target, boolean met, int monthsLeft) {

  /** Whether the goal takes fewer or more than the target. */
  public GoalDirection direction() {
    return switch (goal) {
      case TRAFFIC_UNDER_CONTROL, CRIME_UNDER_CONTROL -> GoalDirection.FEWER_THAN;
      case GROWN_TO_METROPOLIS, GOOD_CITY_RATING -> GoalDirection.MORE_THAN;
    };
  }
}
