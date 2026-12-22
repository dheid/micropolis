package micropolisj.gameplay.persistence;

import static micropolisj.foundation.map.TileConstants.PWRBIT;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.Test;

class ExtendedTilesSectionTest {

  private static byte[] written(char[]... map) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ExtendedTilesSection.write(new DataOutputStream(bytes), map);
    return bytes.toByteArray();
  }

  private static List<ExtendedTile> read(IntPredicate knownTile, int... indexesAndNumbers)
      throws IOException {
    int count = indexesAndNumbers.length / 2;
    ByteBuffer content = ByteBuffer.allocate(4 + 4 * count).putInt(count);
    for (int value : indexesAndNumbers) {
      content.putShort((short) value);
    }
    return ExtendedTilesSection.read(
        new DataInputStream(new ByteArrayInputStream(content.array())),
        content.capacity(),
        knownTile);
  }

  @Test
  void writesNothingForAMapOfClassicTiles() throws IOException {
    assertThat(written(new char[] {0, (char) (1023 | PWRBIT)})).isEmpty();
  }

  @Test
  void writesTheHigherNumbersByColumnsWithoutThePower() throws IOException {
    char[][] map = {{0, 1025}, {(char) (1024 | PWRBIT), 0}};

    assertThat(written(map))
        .isEqualTo(
            ByteBuffer.allocate(20)
                .put(new byte[] {'X', 'T', 'I', 'L'})
                .putInt(12)
                .putInt(2)
                .putShort((short) 1)
                .putShort((short) 1024)
                .putShort((short) 2)
                .putShort((short) 1025)
                .array());
  }

  @Test
  void takesOnlyEntriesOfKnownModernTilesOnTheMap() throws IOException {
    IntPredicate knownTile = number -> number == 1024 || number == 5;

    assertThat(read(knownTile, 12_000, 1024, 0, 5, 1, 1025, 11_999, 1024))
        .containsExactly(new ExtendedTile(11_999, 1024));
  }

  @Test
  void putsTheNumberIntoItsCellAndKeepsThePower() {
    char[][] map = {{0, 0}, {PWRBIT, 0}};

    ExtendedTilesSection.apply(List.of(new ExtendedTile(1, 1024)), map);

    assertThat(map[1][0]).isEqualTo((char) (1024 | PWRBIT));
  }

  @Test
  void leavesACellOutsideOfTheMapAlone() {
    char[][] map = {{0, 0}};

    ExtendedTilesSection.apply(List.of(new ExtendedTile(2, 1024)), map);

    assertThat(map[0]).containsExactly((char) 0, (char) 0);
  }
}
