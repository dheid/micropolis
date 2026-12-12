package micropolisj.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlaytestTest {

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private int run(String commands, String... args) {
    return Playtest.run(
        args,
        new ByteArrayInputStream(commands.getBytes(UTF_8)),
        new PrintStream(out, true, UTF_8));
  }

  @Test
  void playsCommandsFromTheInput() {
    assertThat(run("new 1\nstep 10 none\n")).isZero();
  }

  @Test
  void takesLimitsFromOutside() {
    run("new 1\nstep 10 none\n", "--max-steps", "5", "--max-commands", "3");

    assertThat(out.toString(UTF_8)).contains("steps=5 stop=limit", "reason=max-steps");
  }

  @ParameterizedTest
  @ValueSource(strings = {"--bogus 1", "--max-steps", "--max-steps x", "--max-commands 0"})
  void rejectsUnknownOptions(String options) {
    assertThat(run("", options.split(" "))).isEqualTo(2);
  }
}
