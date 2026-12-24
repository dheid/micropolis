package micropolisj;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every sound of the modern set is made by a script of the repository, so that it can be generated
 * again (docs/EXTENDING.md).
 */
class ModernSoundsSourcesTest {
  private static final Path SOUNDS =
      Path.of("../micropolis-sounds/src/main/resources/sounds/modern");
  private static final Path SCRIPTS = Path.of("../tools/sounds");

  private static Set<String> soundFiles() throws IOException {
    try (Stream<Path> files = Files.walk(SOUNDS)) {
      return files
          .map(file -> SOUNDS.relativize(file).toString().replace('\\', '/'))
          .filter(name -> name.endsWith(".wav") || name.endsWith(".mp3"))
          .collect(Collectors.toSet());
    }
  }

  @Test
  void listsEveryModernSoundWithTheScriptThatMakesIt() throws IOException {
    String table = Files.readString(SOUNDS.resolve("SOURCES.md"), StandardCharsets.UTF_8);

    assertThat(
            ModernSoundsSources.problems(
                soundFiles(), table, script -> Files.isRegularFile(SCRIPTS.resolve(script))))
        .isEmpty();
  }
}
