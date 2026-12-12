package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveTargetTest {

  @TempDir Path directory;

  private final List<File> asked = new ArrayList<>();

  private File existing(String name) throws IOException {
    return Files.createFile(directory.resolve(name)).toFile();
  }

  private boolean decline(File file) {
    asked.add(file);
    return false;
  }

  @Test
  void addsTheCitySuffix() {
    File chosen = directory.resolve("town").toFile();

    assertThat(SaveTarget.of(chosen, this::decline))
        .contains(directory.resolve("town.cty").toFile());
  }

  @Test
  void doesNotAskForANewFile() {
    SaveTarget.of(directory.resolve("town.cty").toFile(), this::decline);

    assertThat(asked).isEmpty();
  }

  @Test
  void asksForTheFileThatExistsOnlyWithTheSuffix() throws IOException {
    File city = existing("town.cty");

    SaveTarget.of(directory.resolve("town").toFile(), this::decline);

    assertThat(asked).containsExactly(city);
  }

  @Test
  void savesNowhereWhenReplacingIsDeclined() throws IOException {
    assertThat(SaveTarget.of(existing("town.cty"), this::decline)).isEmpty();
  }

  @Test
  void keepsTheFileWhenReplacingIsConfirmed() throws IOException {
    File city = existing("town.cty");

    assertThat(SaveTarget.of(city, file -> true)).contains(city);
  }
}
