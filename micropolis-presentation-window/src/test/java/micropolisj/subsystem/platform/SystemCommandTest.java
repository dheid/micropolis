package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class SystemCommandTest {
  private static final String JAVA =
      Path.of(System.getProperty("java.home"), "bin", "java").toString();

  private final SystemCommand command = new SystemCommand();

  @Test
  void getsWhatTheProgramPrints() {
    assertThat(command.apply(List.of(JAVA, "--version"))).contains("Runtime Environment");
  }

  @Test
  void getsNothingFromAFailingProgram() {
    assertThat(command.apply(List.of(JAVA, "--no-such-option"))).isEmpty();
  }

  @Test
  void getsNothingFromAMissingProgram() {
    assertThat(command.apply(List.of("micropolis-no-such-program"))).isEmpty();
  }
}
