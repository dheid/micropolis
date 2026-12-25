package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.RunSectionBytes.HEAD_LENGTH;
import static micropolisj.gameplay.persistence.RunSectionBytes.plain;
import static micropolisj.gameplay.persistence.RunSectionBytes.plainRun;
import static micropolisj.gameplay.persistence.RunSectionBytes.read;
import static micropolisj.gameplay.persistence.RunSectionBytes.run;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Sections of a run that no game writes, or only a newer one. */
class DamagedRunSectionTest {

  @TempDir private Path dir;

  @Test
  void readsTheLayoutTheDocumentDescribes() throws IOException {
    assertThat(read(dir, plain())).isEqualTo(plainRun(0, 0, List.of()));
  }

  @Test
  void skipsWhatANewerGameAppended() throws IOException {
    byte[] longer = Arrays.copyOf(plain(), HEAD_LENGTH + 12);

    assertThat(read(dir, longer)).isEqualTo(plainRun(0, 0, List.of()));
  }

  @Test
  void dropsARunOfANewerLayout() throws IOException {
    assertThat(read(dir, run(2, 0, 0, 0, 0, 0, 0))).isNull();
  }

  @Test
  void dropsARunWithAnUnknownStart() throws IOException {
    assertThat(read(dir, run(1, 99, 0, 0, 0, 0, 0))).isNull();
  }

  @Test
  void dropsARunWithAnUnknownMode() throws IOException {
    assertThat(read(dir, run(1, 0, 0, 0, 99, 0, 0))).isNull();
  }

  @Test
  void rejectsAYearThatIsCutOff() {
    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() -> read(dir, run(1, 0, 0, 0, 0, 2, 1)));
  }

  @Test
  void rejectsACountThatNoSectionHolds() {
    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() -> read(dir, run(1, 0, 0, 0, 0, Integer.MAX_VALUE, 0)));
  }

  @Test
  void rejectsAHeadThatIsCutOff() {
    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() -> read(dir, Arrays.copyOf(plain(), HEAD_LENGTH - 1)));
  }

  @Test
  void rejectsASectionWithoutAVersion() {
    assertThatExceptionOfType(CityFileFormatException.class)
        .isThrownBy(() -> read(dir, new byte[3]));
  }
}
