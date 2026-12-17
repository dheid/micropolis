package micropolisj.presentation.client.scenario;

import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Random;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityStorage;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * The city files of the scenarios as they are shipped with the game ({@code scenarios/SOURCE.md}).
 * They are read from the game itself and never written, so a scenario can be played again and
 * again.
 */
public final class ShippedScenario {

  private static final String PARAGRAPH_BREAK = "<br><br>";

  private ShippedScenario() {}

  /** The briefing of the original that tells the player what happened and what to achieve. */
  public static String briefing(Scenario scenario) {
    return GuiStrings.STRINGS.getString("scenario." + scenario.getKey());
  }

  /** The last paragraph of the briefing, which states what the player has to do and by when. */
  public static String goal(Scenario scenario) {
    String briefing = briefing(scenario);
    return briefing.substring(briefing.lastIndexOf(PARAGRAPH_BREAK) + PARAGRAPH_BREAK.length());
  }

  /** The city file as it is shipped with the game; the caller closes it. */
  public static InputStream shippedFile(Scenario scenario) {
    InputStream in =
        ShippedScenario.class.getResourceAsStream("/scenarios/" + scenario.getKey() + ".cty");
    checkState(in != null, "Missing scenario city %s", scenario.getKey());
    return in;
  }

  /** The tiles of the city of the scenario as it starts; the previews only look at it. */
  public static TileView previewTiles(Scenario scenario) {
    City city = new City(new Random(0));
    startIn(city.getStorage(), scenario);
    return city.getMapSource().tiles();
  }

  /**
   * Replaces the city of {@code storage} with the city of the scenario and starts the scenario on
   * it.
   */
  public static void startIn(CityStorage storage, Scenario scenario) {
    try (InputStream shipped = shippedFile(scenario)) {
      storage.openScenario(shipped, scenario);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the city of scenario " + scenario.getKey(), e);
    }
  }
}
