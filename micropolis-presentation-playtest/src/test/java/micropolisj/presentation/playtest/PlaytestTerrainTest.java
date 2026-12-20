package micropolisj.presentation.playtest;

import static micropolisj.presentation.playtest.PlaytestCommands.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.presentation.playtest.protocol.CommandException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A city founded on a terrain sketch. */
class PlaytestTerrainTest {

  static final String SKETCH = "src/test/resources/micropolisj/presentation/playtest/terrain.txt";
  static final String TERRAIN = "{'command':'terrain','seed':1990,'file':'" + SKETCH + "'}";

  private final PlaytestSession session = new PlaytestSession(100);

  private static String terrainOf(Path file) {
    return "{'command':'terrain','seed':1,'file':" + SessionRun.quoted(file) + "}";
  }

  @Test
  void theSavedCityHasTheTerrainOfTheSketch(@TempDir Path folder)
      throws CommandException, IOException {
    Path saved = folder.resolve("berlin.cty");
    run(session, TERRAIN, "{'command':'save','file':" + SessionRun.quoted(saved) + "}");

    City loaded = new City(new Random(1));
    try (InputStream in = Files.newInputStream(saved)) {
      loaded.getStorage().open(in);
    }

    assertThat((int) loaded.getCityMap().getTile(43, 43)).isEqualTo(TileConstants.RIVER);
  }

  @Test
  void rejectsABadSketchWithLineAndColumn(@TempDir Path folder) throws IOException {
    Path sketch = Files.writeString(folder.resolve("bad.txt"), ".x\n".repeat(100));

    assertThatThrownBy(() -> run(session, terrainOf(sketch)))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("line 1, column 2");
  }

  @Test
  void rejectsAMissingSketch(@TempDir Path folder) {
    Path sketch = folder.resolve("missing.txt");

    assertThatThrownBy(() -> run(session, terrainOf(sketch)))
        .isInstanceOf(CommandException.class)
        .hasMessageContaining("cannot read");
  }

  @Test
  void aForecastStartsFromTheSameTerrainAndFunds() throws CommandException {
    String forecast =
        run(
            session,
            TERRAIN,
            "{'command':'funds','amount':5000000}",
            "{'command':'forecast','tool':'ROADS','x':2,'y':2,'steps':1}");

    assertThat(forecast).contains("5000000");
  }
}
