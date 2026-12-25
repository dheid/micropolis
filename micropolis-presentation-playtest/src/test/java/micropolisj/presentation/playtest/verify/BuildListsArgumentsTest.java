package micropolisj.presentation.playtest.verify;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the program needs to start. */
class BuildListsArgumentsTest {

  @TempDir private Path directory;

  private static int run(String... options) {
    return BuildLists.run(options, name -> null, Clock.systemUTC());
  }

  @Test
  void failsWithoutTheVariableThatNamesTheKey() {
    assertThat(run("--submissions=" + directory, "--out=" + directory.resolve("out"))).isOne();
  }

  @Test
  void failsForAnUnknownArgument() {
    assertThat(run("--key=secret")).isOne();
  }
}
