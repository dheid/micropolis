package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Reading city files, which may come from anywhere. */
class CityReaderTest {

  /** The length of a city in the classic layout. */
  private static final int CLASSIC_LENGTH = 27_120;

  /** The signature of the sections and a format version that no game reads yet. */
  private static final byte[] NEWER_FORMAT = {'S', 'E', 'C', 'T', 'I', 'O', 'N', 'S', 0, 99};

  private final FakePrompts prompts = new FakePrompts();
  private final City played = new City(new Random(1));
  private final CityReader reader = new CityReader(() -> new City(new Random(2)), new NoSeenRuns());

  @TempDir private Path dir;

  private File file(String name) {
    return dir.resolve(name).toFile();
  }

  private File foreignFile() throws IOException {
    return Files.writeString(dir.resolve("other.cty"), "x").toFile();
  }

  @Test
  void readsASavedCity() throws IOException {
    AtomicFile.write(dir.resolve("saved.cty"), played.getStorage()::save);

    assertThat(reader.read(file("saved.cty"), prompts))
        .isCompletedWithValueMatching(Optional::isPresent);
  }

  @Test
  void readsNothingFromAForeignFile() throws IOException {
    assertThat(reader.read(foreignFile(), prompts)).isCompletedWithValue(Optional.empty());
  }

  @Test
  void answersOnlyOnceThePlayerHasClosedTheMessage() throws IOException {
    prompts.setAnswered(new CompletableFuture<>());

    assertThat(reader.read(foreignFile(), prompts)).isNotDone();
  }

  @Test
  void saysThatAForeignFileIsNotACity() throws IOException {
    File foreign = foreignFile();
    reader.read(foreign, prompts);

    assertThat(prompts.getErrors())
        .containsExactly(CityFileNames.message("main.error_not_a_city", foreign));
  }

  @Test
  void saysThatACityOfANewerFormatNeedsANewerGame() throws IOException {
    byte[] classic = Arrays.copyOf(played.getStorage().toBytes(), CLASSIC_LENGTH);
    byte[] newer = Arrays.copyOf(classic, CLASSIC_LENGTH + NEWER_FORMAT.length);
    System.arraycopy(NEWER_FORMAT, 0, newer, CLASSIC_LENGTH, NEWER_FORMAT.length);
    File file = Files.write(dir.resolve("newer.cty"), newer).toFile();
    reader.read(file, prompts);

    assertThat(prompts.getErrors())
        .containsExactly(CityFileNames.message("main.error_newer_city", file));
  }

  @Test
  void saysThatAMissingFileCannotBeOpened() {
    reader.read(file("absent.cty"), prompts);

    assertThat(prompts.getErrors())
        .containsExactly(CityFileNames.message("main.error_open_city", file("absent.cty")));
  }
}
