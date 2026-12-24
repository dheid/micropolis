package micropolisj.presentation.client.goal;

import micropolisj.gameplay.goal.CityGoal;

/**
 * A goal in the dialog.
 *
 * @param goal the goal
 * @param name its name
 * @param condition a sentence that says what it takes
 * @param chosen whether the city has it
 */
public record GoalChoice(CityGoal goal, String name, String condition, boolean chosen) {}
