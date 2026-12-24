package micropolisj.presentation.client.scenario;

import java.text.MessageFormat;
import java.util.regex.Pattern;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedNumbers;

/** Words the card of the running scenario in the language of the game. */
final class ScenarioCardTexts {
  private static final int MONTHS_PER_YEAR = 12;
  // the target stands in the middle of the bar unless the value is more than twice as much
  private static final int SCALE_IN_TARGETS = 2;
  // the goal is a sentence of its own, which the spoken sentence continues
  private static final Pattern FINAL_STOP = Pattern.compile("[.。।]$");

  private ScenarioCardTexts() {}

  static ScenarioCardRow rowOf(ScenarioCard card) {
    String goal = string("scenarios.goal." + card.goal().name());
    String value = text("scenarios.card.value." + card.goal().name(), number(card.current()));
    String needed = text("scenarios.card.needed." + card.direction().name(), number(card.target()));
    String time = timeLeft(card.monthsLeft());
    String verdict = card.met() ? string("scenarios.card.met") : "";
    String spokenGoal = FINAL_STOP.matcher(goal).replaceFirst("");
    String spoken =
        card.met()
            ? text("scenarios.card.spoken_met", spokenGoal, value, needed, time, verdict)
            : text("scenarios.card.spoken", spokenGoal, value, needed, time);
    float scale = Math.max(SCALE_IN_TARGETS * card.target(), card.current());
    return new ScenarioCardRow(
        goal,
        value,
        needed,
        time,
        verdict,
        spoken,
        Math.max(0, card.current()) / scale,
        card.target() / scale,
        card.direction());
  }

  /** Whole years are easier to grasp than dozens of months. */
  private static String timeLeft(int months) {
    int years = months / MONTHS_PER_YEAR;
    int rest = months % MONTHS_PER_YEAR;
    if (years == 0) {
      return text("scenarios.card.left", text("scenarios.card.months", rest));
    }
    String whole = text("scenarios.card.years", years);
    return text(
        "scenarios.card.left",
        rest == 0
            ? whole
            : text("scenarios.card.years_months", whole, text("scenarios.card.months", rest)));
  }

  private static String number(int value) {
    return LocalizedNumbers.number(value);
  }

  private static String string(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  private static String text(String key, Object... values) {
    return MessageFormat.format(string(key), values);
  }
}
