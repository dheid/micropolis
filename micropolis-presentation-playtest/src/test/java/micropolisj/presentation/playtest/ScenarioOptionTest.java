package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import micropolisj.presentation.playtest.protocol.CommandException;
import micropolisj.presentation.playtest.scenario.Scenario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScenarioOptionTest {

  @TempDir private Path folder;

  @Test
  void playsTheInputAfterTheScriptOfAScenario() {
    SessionRun session = new SessionRun(folder);
    session.run(
        "{\"command\":\"status\",\"full\":true}\n", "--scenario", "first-town", "--max-steps", "5");

    assertThat(session.output()).contains("\"end\":\"STEP_LIMIT\"");
  }

  @Test
  void takesTheLimitsOfAScenario() throws IOException, CommandException {
    SessionRun session = new SessionRun(folder);
    session.run("", "--scenario", "broke-city", "--report", session.report().toString());

    assertThat(session.report().resolve("session.json"))
        .content(UTF_8)
        .contains("\"maxSteps\":" + Scenario.named("broke-city").maxSteps());
  }
}
