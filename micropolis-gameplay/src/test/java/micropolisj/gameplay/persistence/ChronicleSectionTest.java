package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;

class ChronicleSectionTest {

  private static final ChronicleContent KEPT =
      new ChronicleContent(
          List.of(
              new ChronicleEntry(ChronicleEvent.FOUNDED, 0),
              new ChronicleEntry(ChronicleEvent.TORNADO, 300)),
          Set.of(ChronicleEvent.FIRST_AIRPORT),
          /* inDeficit= */ true);

  private static byte[] saved(ChronicleContent content) {
    return CityFile.toBytes(
        ExampleCity.VALUES.withChronicle(content),
        new History(),
        new char[HEIGHT][WIDTH],
        (x, y) -> false);
  }

  private static CityRecord read(byte[] file) throws IOException {
    return CityFile.read(new ByteArrayInputStream(file), new char[HEIGHT][WIDTH], new History());
  }

  private static ChronicleContent entries(int count) {
    return new ChronicleContent(
        Stream.iterate(0, time -> time + 48)
            .limit(count)
            .map(time -> new ChronicleEntry(ChronicleEvent.TORNADO, time))
            .toList(),
        Set.of(),
        /* inDeficit= */ false);
  }

  @Test
  void readsBackTheChronicleItWrites() throws IOException {
    assertThat(read(saved(KEPT)).chronicle()).isEqualTo(KEPT);
  }

  @Test
  void readsNoChronicleFromAFileWithoutTheSection() throws IOException {
    assertThat(read(SectionedCity.classicBytes()).chronicle()).isNull();
  }

  @Test
  void neverMakesAFileThatOlderReleasesTakeForOneWithAHeader() {
    assertThat(IntStream.rangeClosed(0, Chronicle.MAX_ENTRIES))
        .map(count -> saved(entries(count)).length)
        .noneMatch(length -> length >= 27_248 && length <= 27_264);
  }

  @Test
  void readsBackAChronicleThatNeededPadding() throws IOException {
    ChronicleContent content = entries(13);

    assertThat(read(saved(content)).chronicle()).isEqualTo(content);
  }
}
