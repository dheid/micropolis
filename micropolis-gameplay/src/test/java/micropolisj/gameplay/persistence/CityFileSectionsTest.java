package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.CLASSIC_LENGTH;
import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.budgetSection;
import static micropolisj.gameplay.persistence.SectionedCity.classicBytes;
import static micropolisj.gameplay.persistence.SectionedCity.classicModeSection;
import static micropolisj.gameplay.persistence.SectionedCity.savedBytes;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.common.primitives.Bytes;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The versioned sections after the classic layout of a city file. */
class CityFileSectionsTest {

  @TempDir private Path dir;

  private Path written(byte[] content) throws IOException {
    return Files.write(dir.resolve("city.cty"), content);
  }

  private static CityRecord read(Path file) throws IOException {
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  @Test
  void writesTheFormatVersionTheBudgetAndTheModeAfterTheClassicLayout() throws IOException {
    byte[] budget = budgetSection(36, 0, 0, 0, 0, 0, 9, 32, 1000, 1000);

    assertThat(savedBytes()).isEqualTo(sectioned(1, Bytes.concat(budget, classicModeSection())));
  }

  @Test
  void readsAFileWithoutVersionAsBefore() throws IOException {
    Path file = written(classicBytes());

    assertThat(read(file)).isEqualTo(ExampleCity.LOADED_WITHOUT_MODE);
  }

  @Test
  void skipsSectionsItDoesNotKnow() throws IOException {
    Path file = written(sectioned(1, section("MODS", 3, new byte[] {1, 2, 3})));

    assertThat(read(file)).isEqualTo(ExampleCity.LOADED_WITHOUT_MODE);
  }

  @Test
  void rejectsAFileOfANewerFormatVersion() throws IOException {
    Path file = written(sectioned(2, new byte[0]));

    assertThatThrownBy(() -> read(file))
        .isInstanceOfSatisfying(
            NewerCityFileException.class, e -> assertThat(e.getFormatVersion()).isEqualTo(2));
  }

  @Test
  void rejectsASectionLongerThanTheFile() throws IOException {
    Path file = written(sectioned(1, section("MODS", 4, new byte[] {1, 2, 3})));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void rejectsASectionWithANegativeLength() throws IOException {
    Path file = written(sectioned(1, section("MODS", -1, new byte[0])));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void rejectsATruncatedSectionHeader() throws IOException {
    Path file = written(sectioned(1, new byte[] {'M', 'O'}));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void rejectsATruncatedVersion() throws IOException {
    byte[] signature = "SECTIONS\0".getBytes(StandardCharsets.US_ASCII);
    byte[] bytes = Arrays.copyOf(classicBytes(), CLASSIC_LENGTH + signature.length);
    System.arraycopy(signature, 0, bytes, CLASSIC_LENGTH, signature.length);
    Path file = written(bytes);

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }
}
