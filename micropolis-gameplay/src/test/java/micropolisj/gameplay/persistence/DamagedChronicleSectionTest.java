package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.chronicled;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DamagedChronicleSectionTest {

  private static CityRecord read(byte[] file) throws IOException {
    return CityFile.read(new ByteArrayInputStream(file), new char[HEIGHT][WIDTH], new History());
  }

  /** A city file whose only section is a chronicle with the given count and entries. */
  private static byte[] file(int count, int... codesAndTimes) throws IOException {
    ByteArrayOutputStream content = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(content);
    out.writeInt(0);
    out.writeShort(count);
    for (int i = 0; i < codesAndTimes.length; i += 2) {
      out.writeByte(codesAndTimes[i]);
      out.writeInt(codesAndTimes[i + 1]);
    }
    return chronicled(content.toByteArray());
  }

  private static ChronicleContent only(ChronicleEvent event, int cityTime) {
    return new ChronicleContent(
        List.of(new ChronicleEntry(event, cityTime)), Set.of(), /* inDeficit= */ false);
  }

  @Test
  void skipsAMomentThatOnlyANewerGameKnows() throws IOException {
    byte[] file = file(2, 200, 5, ChronicleEvent.TORNADO.getCode(), 7);

    assertThat(read(file).chronicle()).isEqualTo(only(ChronicleEvent.TORNADO, 7));
  }

  @Test
  void dateBeforeTheStartOfTimeCountsAsTheStart() throws IOException {
    byte[] file = file(1, ChronicleEvent.FLOOD.getCode(), -5);

    assertThat(read(file).chronicle()).isEqualTo(only(ChronicleEvent.FLOOD, 0));
  }

  @Test
  void rejectsASectionWithoutItsHead() throws IOException {
    byte[] file = chronicled(new byte[4]);

    assertThatThrownBy(() -> read(file))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("too short");
  }

  @Test
  void rejectsMoreEntriesThanAChronicleKeeps() throws IOException {
    byte[] file = file(Chronicle.MAX_ENTRIES + 1);

    assertThatThrownBy(() -> read(file))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("too many");
  }

  @Test
  void rejectsMoreEntriesThanTheSectionHolds() throws IOException {
    byte[] file = file(3, ChronicleEvent.TORNADO.getCode(), 7);

    assertThatThrownBy(() -> read(file))
        .isInstanceOf(CityFileFormatException.class)
        .hasMessageContaining("too short");
  }

  /** No entry, one entry, a count beyond the content and a kind that this game does not know. */
  static Stream<Arguments> contents() {
    return Stream.of(
            new byte[] {0, 0, 0, 0, 0, 0},
            new byte[] {0, 0, 0, 0, 0, 1, 16, 0, 0, 1, 0},
            new byte[] {-1, -1, -1, -1, -1, -1},
            new byte[] {0, 0, 0, 0, 0, 1, -56, -1, -1, -1, -1})
        .map(content -> Arguments.of((Object) content));
  }

  @MethodSource("contents")
  @FuzzTest(maxDuration = "5m")
  void readsOrRejectsAnyChronicleSection(byte[] content) throws IOException {
    byte[] file = chronicled(content);
    try {
      read(file);
    } catch (CityFileFormatException rejected) {
      assertThat(rejected).hasMessageContaining("chronicle");
    }
  }
}
