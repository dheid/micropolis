package micropolisj.presentation.client.scenario;

import java.text.MessageFormat;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * Tells the player which scenario has started and what its goal is, as a message of the message
 * pane. The original game announces nothing at that point (the briefing is shown in the list of
 * scenarios), so the player switches this on.
 */
@RequiredArgsConstructor
public final class ScenarioAnnouncer {

  private final BooleanSupplier enabled;
  private final Consumer<String> messages;

  /** Adds the announcement of the scenario to the messages, if the player wants it. */
  public void announce(Scenario scenario) {
    if (enabled.getAsBoolean()) {
      messages.accept(
          MessageFormat.format(
              GuiStrings.STRINGS.getString("scenario.announcement"),
              scenario.getTitle(),
              ShippedScenario.goal(scenario)));
    }
  }
}
