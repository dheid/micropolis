package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CityFileBytesTest {
  /** The C++ engine of the GPL release appends a 24,000 byte map overlay to the classic layout. */
  private static final int OVERLAY_FILE_LENGTH = 51_120;

  @TempDir private Path dir;

  private byte[] read(byte[] content) throws IOException {
    return CityFileBytes.read(Files.write(dir.resolve("city.cty"), content)).city().readAllBytes();
  }

  private static byte[] withOverlay(int length) {
    byte[] content = Arrays.copyOf(SectionedCity.classicBytes(), length);
    Arrays.fill(content, SectionedCity.CLASSIC_LENGTH, length, (byte) 7);
    return content;
  }

  @Test
  void readsACityFromAStream() throws IOException {
    assertThat(
            CityFileBytes.read(new ByteArrayInputStream(SectionedCity.classicBytes()))
                .city()
                .readAllBytes())
        .isEqualTo(SectionedCity.classicBytes());
  }

  @Test
  void rejectsAStreamOfTheWrongSize() {
    assertThatThrownBy(() -> CityFileBytes.read(new ByteArrayInputStream(new byte[10])))
        .isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void ignoresTheOverlayOfTheCppEngine() throws IOException {
    assertThat(read(withOverlay(OVERLAY_FILE_LENGTH))).isEqualTo(SectionedCity.classicBytes());
  }

  @Test
  void rejectsATruncatedOverlay() {
    assertThatThrownBy(() -> read(withOverlay(OVERLAY_FILE_LENGTH - 1)))
        .isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void rejectsAnOverlayThatIsTooLong() {
    assertThatThrownBy(() -> read(withOverlay(OVERLAY_FILE_LENGTH + 1)))
        .isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void keepsTheSectionsOfAFileAsLongAsAnOverlayFile() throws IOException {
    byte[] unknownContent = new byte[OVERLAY_FILE_LENGTH - SectionedCity.CLASSIC_LENGTH - 18];
    byte[] file =
        SectionedCity.sectioned(
            1, SectionedCity.section("XTRA", unknownContent.length, unknownContent));

    assertThat(read(file)).hasSize(OVERLAY_FILE_LENGTH).isEqualTo(file);
  }
}
