package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** A city file has no room for the numbers of the modern mode yet. */
class ModernTileFileTest {

  @Test
  void writesDirtWithoutFlagsForANumberTheLayoutCannotHold() throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    char[][] map = {{(char) (1024 | TileConstants.PWRBIT)}};

    CityFileCodec.writeMap(map, (x, y) -> true, new DataOutputStream(bytes));

    assertThat(bytes.toByteArray()).containsExactly(0, 0);
  }

  @Test
  void replacesANumberWithoutATileByDirt() {
    char[][] map = {{1024}};

    MapSanitizer.sanitize(map);

    assertThat(map[0][0]).isEqualTo(TileConstants.DIRT);
  }
}
