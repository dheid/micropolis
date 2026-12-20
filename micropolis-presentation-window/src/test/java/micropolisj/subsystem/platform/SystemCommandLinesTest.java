package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class SystemCommandLinesTest {
  private static final String JAVA =
      Path.of(System.getProperty("java.home"), "bin", "java").toString();

  private final SystemCommandLines commands = new SystemCommandLines();

  @Test
  void getsTheLinesTheProgramPrints() {
    try (Stream<String> lines = commands.apply(List.of(JAVA, "--version"))) {
      assertThat(lines).anyMatch(line -> line.contains("Runtime Environment"));
    }
  }

  @Test
  void getsNoLinesFromAMissingProgram() {
    try (Stream<String> lines = commands.apply(List.of("micropolis-no-such-program"))) {
      assertThat(lines).isEmpty();
    }
  }
}
