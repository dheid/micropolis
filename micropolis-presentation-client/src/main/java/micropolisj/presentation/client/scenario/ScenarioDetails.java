package micropolisj.presentation.client.scenario;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * What the player reads about a scenario before starting it, as plain text that any front end can
 * show.
 *
 * @param scenario the scenario
 * @param title its name
 * @param facts the year it starts in, the funds it starts with and the years the player has
 * @param goal what the city must have achieved by the deadline
 * @param briefing the briefing of the original, paragraphs separated by an empty line
 */
public record ScenarioDetails(
    Scenario scenario, String title, String facts, String goal, String briefing) {

  private static final String HTML_PARAGRAPH_BREAK = "<br><br>";
  private static final String PARAGRAPH_BREAK = "\n\n";

  /** The details of every scenario, in the order of the list. */
  public static List<ScenarioDetails> all() {
    return Arrays.stream(Scenario.values()).map(ScenarioDetails::forScenario).toList();
  }

  /** The details of {@code scenario}. */
  public static ScenarioDetails forScenario(Scenario scenario) {
    String facts =
        MessageFormat.format(
            GuiStrings.STRINGS.getString("scenarios.facts"),
            scenario.getStartYear(),
            GameFormats.funds(scenario.getStartFunds()),
            scenario.getDeadlineYears());
    String goal = GuiStrings.STRINGS.getString("scenarios.goal." + scenario.getGoal().name());
    String briefing =
        ShippedScenario.briefing(scenario).replace(HTML_PARAGRAPH_BREAK, PARAGRAPH_BREAK);
    return new ScenarioDetails(scenario, scenario.getTitle(), facts, goal, briefing);
  }
}
