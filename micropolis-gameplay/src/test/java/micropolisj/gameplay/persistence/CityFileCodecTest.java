package micropolisj.gameplay.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import org.junit.jupiter.api.Test;

class CityFileCodecTest {
  private static final CityRecord CITY =
      new CityRecord(
          1,
          2,
          3,
          4,
          5,
          6,
          7,
          8,
          9,
          10,
          11,
          12,
          2,
          3,
          500,
          1234,
          /* autoBulldoze= */ true,
          /* autoBudget= */ false,
          /* autoGo= */ true,
          9,
          Speed.FAST,
          0.5,
          0.25,
          1.0,
          TaxYear.unbooked(9),
          /* scenario= */ null,
          /* chronicle= */ null,
          // the classic block holds no mode, so it reads as the default one with the classic rules
          GameMode.DEFAULT,
          Set.of(),
          LoanBalance.NONE,
          /* goals= */ List.of(),
          /* run= */ null,
          ClassicHeader.NONE);

  private static DataInputStream input(ByteArrayOutputStream bytes) {
    return new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
  }

  private static ByteArrayOutputStream written() throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    CityFileCodec.writeRecord(CITY, new DataOutputStream(bytes));
    return bytes;
  }

  @Test
  void readsBackWhatItWrites() throws IOException {
    assertThat(CityFileCodec.readRecord(input(written()))).isEqualTo(CITY);
  }

  @Test
  void fillsTheMiscellaneousSection() throws IOException {
    assertThat(written().size()).isEqualTo(240);
  }

  @Test
  void dropsTheBitsOfTheClassicGameFromTheMap() throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    new DataOutputStream(bytes).writeShort(1024 | 2048 | 4096 | 8192 | 16_384 | 5);
    char[][] map = new char[1][1];
    CityFileCodec.readMap(map, input(bytes));

    assertThat(map[0][0]).isEqualTo((char) 5);
  }

  @Test
  void marksBulldozableTiles() throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    CityFileCodec.writeMap(new char[1][1], (x, y) -> true, new DataOutputStream(bytes));

    assertThat(input(bytes).readShort() & 4096).isEqualTo(4096);
  }
}
