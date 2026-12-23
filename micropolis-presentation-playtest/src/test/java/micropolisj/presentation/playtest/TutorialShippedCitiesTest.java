package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CheckpointCodec;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The lessons ship their cities settled, as checkpoints: a script builds the town, and it is then
 * left alone until its overlays and its evaluation show the problem, so that starting a lesson
 * simulates nothing. After a change to a script or to the simulation the test writes the fresh file
 * to build/tutorial/, to be copied over the shipped one.
 */
class TutorialShippedCitiesTest {
  // a loaded city lists its problems only after two rounds of the yearly evaluation
  private static final int SETTLING_WEEKS = 96;
  private static final int STEPS_PER_WEEK = 32;

  @ParameterizedTest
  @ValueSource(strings = {"money", "safety", "smog"})
  void theShippedCityIsTheOneItsScriptBuilds(String lesson, @TempDir Path folder)
      throws IOException {
    String name = lesson + ".cty";
    String script = Files.readString(Path.of("src/test/resources/tutorial", lesson + ".jsonl"));
    Playtest.run(
        new String[0],
        new ByteArrayInputStream(
            script
                .replace("\"build/" + name + "\"", SessionRun.quoted(folder.resolve(name)))
                .getBytes(UTF_8)),
        new PrintStream(new ByteArrayOutputStream(), true, UTF_8));
    City settled = settled(ScriptedCityFiles.built(folder, name));
    write(settled, Path.of("build/tutorial", lesson + ".checkpoint"));

    assertThat(state(ScriptedCityFiles.shippedCheckpoint("/tutorial/" + lesson + ".checkpoint")))
        .isEqualTo(state(settled));
  }

  private static City settled(City city) {
    // after loading, so that rules added since are on too
    city.getSettings().setMode(GameMode.MODERN);
    for (int i = 0; i < SETTLING_WEEKS * STEPS_PER_WEEK; i++) {
      city.getSimulation().step().animate();
    }
    return city;
  }

  private static void write(City city, Path file) throws IOException {
    Files.createDirectories(file.toAbsolutePath().getParent());
    try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
      CheckpointCodec.write(city.getStorage().getCheckpoints().capture(), out);
    }
  }

  private static List<Object> state(City city) {
    return List.of(
        ScriptedCityFiles.tiles(city),
        city.getSimulation().time().getCityTime(),
        city.getBudget().getTotalFunds(),
        city.getBudget().getCityTax(),
        city.getBudget().getPolicePercent(),
        city.getBudget().getFirePercent(),
        city.getSettings().getOptions());
  }
}
