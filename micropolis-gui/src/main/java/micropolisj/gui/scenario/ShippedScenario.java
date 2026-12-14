package micropolisj.gui.scenario;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;
import micropolisj.engine.scenario.Scenario;
import micropolisj.gui.text.GuiStrings;

/**
 * The city files of the scenarios as they are shipped with the game ({@code scenarios/SOURCE.md}).
 * They are read from the game itself and never written, so a scenario can be played again and
 * again.
 */
public final class ShippedScenario {

  private ShippedScenario() {}

  /** The briefing of the original that tells the player what happened and what to achieve. */
  public static String briefing(Scenario scenario) {
    return GuiStrings.STRINGS.getString("scenario." + scenario.getKey());
  }

  /** The city file as it is shipped with the game; the caller closes it. */
  public static InputStream shippedFile(Scenario scenario) {
    InputStream in =
        ShippedScenario.class.getResourceAsStream("/scenarios/" + scenario.getKey() + ".cty");
    checkState(in != null, "Missing scenario city %s", scenario.getKey());
    return in;
  }

  /**
   * Replaces {@code city} with the city of the scenario and starts the scenario on it. The engine
   * reads files only, so it loads a copy that is deleted again.
   */
  public static void startIn(Micropolis city, Scenario scenario) {
    try (InputStream shipped = shippedFile(scenario)) {
      Path copy = Files.createTempFile("micropolis-scenario", ".cty");
      try {
        Files.copy(shipped, copy, StandardCopyOption.REPLACE_EXISTING);
        CityStorage.openScenario(copy, scenario, city);
      } finally {
        Files.delete(copy);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the city of scenario " + scenario.getKey(), e);
    }
  }
}
