package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoveFileTest {

  private static final byte[] CITY = "a city".getBytes(StandardCharsets.UTF_8);

  private final SavedRun saved =
      new SavedRun(
          1,
          new RunRecord(RunStart.NEW_MAP, null, 4, 5, 1, GameMode.CLASSIC, Set.of(), List.of(), 9));

  @TempDir private Path dir;
  private Path file;

  @BeforeEach
  void write() throws IOException {
    file = dir.resolve("town.cty.moves");
    MoveFile.write(saved, CITY, file);
  }

  @Test
  void givesBackTheRunOfItsCity() throws IOException {
    assertThat(MoveFile.read(CITY, file)).contains(saved);
  }

  @Test
  void givesNothingForAnotherCity() throws IOException {
    assertThat(MoveFile.read(new byte[3], file)).isEmpty();
  }

  @Test
  void givesNothingWithoutAFile() throws IOException {
    assertThat(MoveFile.read(CITY, dir.resolve("none"))).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 3, 6, 20, 45})
  void refusesATruncatedFile(int length) throws IOException {
    Files.write(file, Arrays.copyOf(Files.readAllBytes(file), length));

    assertThatThrownBy(() -> MoveFile.read(CITY, file)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void refusesAFileThatIsFarTooLarge() throws IOException {
    Files.write(file, Arrays.copyOf(Files.readAllBytes(file), 3 << 20));

    assertThatThrownBy(() -> MoveFile.read(CITY, file)).isInstanceOf(CityFileFormatException.class);
  }
}
