package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class DamagedExtendedTilesSectionTest {

  private static void assertRejected(int length, int count, int contentLength) throws IOException {
    byte[] content = new byte[contentLength];
    if (contentLength >= Integer.BYTES) {
      ByteBuffer.wrap(content).putInt(count);
    }
    byte[] file = sectioned(1, section("XTIL", length, content));

    assertThatThrownBy(() ->
            CityFile.read(new ByteArrayInputStream(file), new char[HEIGHT][WIDTH], new History()))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("tile section");
  }

  @Test
  void rejectsASectionWithoutItsCount() throws IOException {
    assertRejected(2, 0, 2);
  }

  @Test
  void rejectsASectionThatIsCutShort() throws IOException {
    assertRejected(8, 2, 8);
  }

  @Test
  void rejectsASectionThatHoldsMoreThanItsEntries() throws IOException {
    assertRejected(12, 1, 12);
  }

  @Test
  void rejectsMoreEntriesThanTheMapHasCells() throws IOException {
    assertRejected(4 + 4 * 12_001, 12_001, 4 + 4 * 12_001);
  }
}
