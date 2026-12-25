package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.run.RunStart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A run of somebody else is untrusted input. */
class MoveCodecRefusalTest {

  /** Format 1, simulation 1, a new map without scenario, seed 5, id 6, easy, modern, no rules. */
  private static final String HEADER =
      "01"
          + "01"
          + "00"
          + "00"
          + "0000000000000005"
          + "0000000000000006"
          + "00"
          + "01"
          + "0000000000000000";

  /** 9 frames after one move, which follows 2 frames after the start and takes a stroke back. */
  private static final String ONE_UNDO = "09" + "01" + "02" + "02";

  private static byte[] packed(byte[] content) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (DeflaterOutputStream out = new DeflaterOutputStream(bytes)) {
      out.write(content);
    }
    return bytes.toByteArray();
  }

  private static byte[] packed(String hex) throws IOException {
    return packed(HexFormat.of().parseHex(hex));
  }

  /** Pins the layout: a file written by an earlier game must be read the same way. */
  @Test
  void readsTheDocumentedLayout() throws IOException {
    assertThat(MoveCodec.decode(packed(HEADER + ONE_UNDO)).run().moves())
        .containsExactly(new LoggedMove(2, new UndoMove()));
  }

  @ParameterizedTest
  @CsvSource({
    // another format
    "02010000000000000000000500000000000000060001000000000000000000" + "00",
    // no simulation number
    "01000000000000000000000500000000000000060001000000000000000000" + "00",
    // a start that only a later game knows
    "01016300000000000000000500000000000000060001000000000000000000" + "00",
    // an unknown scenario
    "01010163000000000000000500000000000000060001000000000000000000" + "00",
    // an unknown level
    "01010000000000000000000500000000000000060901000000000000000000" + "00",
    // an unknown kind of move
    "0101000000000000000000050000000000000006000100000000000000000001007f",
    // more moves than a log keeps, none of them there
    "01010000000000000000000500000000000000060001000000000000000000c19a0c",
    // more than the content holds
    "0101000000000000000000050000000000000006000100000000000000000005",
    // something behind the last move
    "0101000000000000000000050000000000000006000100000000000000000000ff",
    // longer than a replay follows
    "01010000000000000000000500000000000000060001000000000000000080808001" + "00",
  })
  void refusesContentThatNoGameWrites(String hex) throws IOException {
    byte[] bytes = packed(hex);

    assertThatThrownBy(() -> MoveCodec.decode(bytes)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void refusesATruncatedFile() throws IOException {
    byte[] whole = MoveCodec.encode(CodecRuns.newMap(CodecRuns.everyMove()));
    byte[] half = Arrays.copyOf(whole, whole.length / 2);

    assertThatThrownBy(() -> MoveCodec.decode(half)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void refusesADecompressionBomb() throws IOException {
    byte[] bomb = packed(new byte[50 << 20]);

    assertThatThrownBy(() -> MoveCodec.decode(bomb))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("unpack to more than");
  }

  @Test
  void refusesAFileOfMoreThanOneMegabyte() {
    byte[] large = new byte[MoveCodec.MAX_BYTES + 1];

    assertThatThrownBy(() -> MoveCodec.decode(large))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("larger than");
  }

  @Test
  void doesNotWriteWhatItWouldRefuseToRead() {
    SavedRun endless =
        new SavedRun(
            1,
            CodecRuns.run(
                RunStart.NEW_MAP,
                /* scenario= */ null,
                List.of(new LoggedMove(RunReplayer.MAX_FRAMES, new UndoMove()))));

    assertThatThrownBy(() -> MoveCodec.encode(endless)).isInstanceOf(CityFileFormatException.class);
  }
}
