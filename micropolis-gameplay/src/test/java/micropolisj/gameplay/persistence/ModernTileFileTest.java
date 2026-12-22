package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The classic layout has no room for the numbers of the modern mode. */
class ModernTileFileTest {

  @Test
  void writesDirtWithThePowerForAModernTileWithoutAStandIn() throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    char[][] map = {{(char) (1024 | TileConstants.PWRBIT)}};

    CityFileCodec.writeMap(map, (x, y) -> true, new DataOutputStream(bytes));

    assertThat(bytes.toByteArray()).containsExactly(0x80, 0);
  }

  @Test
  void writesTheStandInWithItsClassicBits() throws IOException {
    ByteArrayOutputStream modern = new ByteArrayOutputStream();
    ByteArrayOutputStream classic = new ByteArrayOutputStream();
    CityFileCodec.writeMap(
        new char[][] {{TileConstants.HPOWER}}, (x, y) -> true, new DataOutputStream(classic));

    CityFileCodec.writeMap(
        new char[][] {{1024}},
        (x, y) -> true,
        new DataOutputStream(modern),
        number -> TileConstants.HPOWER);

    assertThat(modern.toByteArray()).isEqualTo(classic.toByteArray());
  }

  @Test
  void replacesANumberWithoutATileByDirt() {
    char[][] map = {{32_000}};

    MapSanitizer.sanitize(map);

    assertThat(map[0][0]).isEqualTo(TileConstants.DIRT);
  }
}
