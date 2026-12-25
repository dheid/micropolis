package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the splitting cannot work with. */
class SplitRunsFailureTest {

  @TempDir private Path directory;

  @Test
  void failsWithoutItsFolder() {
    assertThat(SplitRuns.run(directory.resolve("missing").toString())).isOne();
  }

  @Test
  void failsForMoreThanOneFolder() {
    assertThat(SplitRuns.run(directory.toString(), directory.toString())).isOne();
  }

  @Test
  void failsForAFileInsteadOfAFolder() throws IOException {
    Path file = Files.writeString(directory.resolve("file"), "text", UTF_8);

    assertThat(SplitRuns.run(file.toString())).isOne();
  }
}
