package micropolisj.presentation.client.goal;

import java.text.MessageFormat;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** The words for a goal and for the progress towards it, in the language of the game. */
final class GoalTexts {
  private static final double PERCENT_SCALE = 0.01;
  private static final int EVERYBODY_PERCENT = 100;

  private GoalTexts() {}

  static String nameOf(CityGoal goal) {
    return GuiStrings.STRINGS.getString("goal." + goal.name());
  }

  /** A sentence that says what the goal takes, with the numbers the game judges it by. */
  static String conditionOf(CityGoal goal) {
    String key = "goal." + goal.name() + ".hint";
    String town = LocalizedNumbers.number(CityGoal.TOWN_POPULATION);
    String years = LocalizedNumbers.number(goal.getYears());
    return switch (goal) {
      case RELIABLE_POWER ->
          text(
              key,
              percent(CityGoal.POWERED_PERCENT),
              years,
              LocalizedNumbers.number(CityGoal.MIN_ZONES));
      case BIG_CITY -> text(key, LocalizedNumbers.number(CityGoal.BIG_POPULATION));
      case BALANCED_BUDGET -> text(key, years, town);
      case FULL_TREASURY -> text(key, GameFormats.funds(CityGoal.FULL_FUNDS));
      case RECOVERY -> text(key, town, percent(EVERYBODY_PERCENT - GoalProgress.FALLEN_PERCENT));
    };
  }

  static String stateOf(GoalProgress progress) {
    if (progress.reached()) {
      return GuiStrings.STRINGS.getString("goals.reached");
    }
    int years = progress.goal().getYears();
    return years == 1
        ? GuiStrings.STRINGS.getString("goals.not_yet")
        : text(
            "goals.progress",
            LocalizedNumbers.number(progress.yearsMet()),
            LocalizedNumbers.number(years));
  }

  private static String percent(int percent) {
    return LocalizedNumbers.percent(percent * PERCENT_SCALE);
  }

  private static String text(String key, Object... values) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), values);
  }
}
