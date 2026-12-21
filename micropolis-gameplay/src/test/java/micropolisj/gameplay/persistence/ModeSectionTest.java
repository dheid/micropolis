package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.classicBytes;
import static micropolisj.gameplay.persistence.SectionedCity.savedBytes;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The section of a city file that keeps the mode of the game. */
class ModeSectionTest {

  @TempDir private Path dir;

  private CityRecord read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  private static byte[] modeSection(int... values) throws IOException {
    ByteBuffer content = ByteBuffer.allocate(values.length * Integer.BYTES);
    content.asIntBuffer().put(values);
    return section("MODE", content.capacity(), content.array());
  }

  @Test
  void readsBackTheModeItWrites() throws IOException {
    CityRecord modern = ExampleCity.VALUES.withMode(GameMode.MODERN);
    byte[] saved =
        CityFile.toBytes(modern, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);

    assertThat(read(saved)).isEqualTo(modern);
  }

  @Test
  void readsBackTheClassicModeItWrites() throws IOException {
    assertThat(read(savedBytes()).mode()).isEqualTo(GameMode.CLASSIC);
  }

  @Test
  void readsAFileWithoutAModeSectionAsModern() throws IOException {
    assertThat(read(sectioned(1, new byte[0])).mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void readsAFileInTheClassicLayoutAsModern() throws IOException {
    assertThat(read(classicBytes()).mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void readsAnUnknownCodeAsModern() throws IOException {
    assertThat(read(sectioned(1, modeSection(7))).mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void readsTheFirstValueOfASectionThatANewerGameExtended() throws IOException {
    assertThat(read(sectioned(1, modeSection(1, 0, 0))).mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void rejectsATooShortModeSection() throws IOException {
    byte[] file = sectioned(1, section("MODE", 2, new byte[2]));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }
}
