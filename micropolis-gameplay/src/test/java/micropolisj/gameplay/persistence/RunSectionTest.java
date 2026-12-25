package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The section of a city file that keeps the run of a city. */
class RunSectionTest {

  private static final RunState RUN =
      new RunState(
          -42L,
          RunStart.SCENARIO,
          Long.MIN_VALUE,
          4800,
          2,
          GameMode.MODERN,
          Set.of(CityRule.DECAYING_POWER_CROSSINGS),
          Collections.nCopies(RunState.MAX_YEARS, new RunYear(500_000, 900)),
          Set.of(RunAid.FUNDS_KEYWORD, RunAid.MODS),
          // the bits of two aids of a newer game
          1L << 17 | 1L << 63);

  @TempDir private Path dir;

  private static byte[] save(CityRecord city) {
    return CityFile.toBytes(city, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  private CityRecord read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  @Test
  void readsBackTheRunItWrites() throws IOException {
    assertThat(read(save(ExampleCity.VALUES.withRun(RUN))).run()).isEqualTo(RUN);
  }

  @Test
  void takesLessThanAKibibyteForAFullRun() {
    assertThat(save(ExampleCity.VALUES.withRun(RUN)).length - save(ExampleCity.VALUES).length)
        .isLessThan(1024);
  }

  @Test
  void writesTheRunBeforeTheChronicle() {
    CityRecord city = ExampleCity.VALUES.withRun(RUN).withChronicle(ChronicleContent.EMPTY);
    String file = new String(save(city), StandardCharsets.ISO_8859_1);

    assertThat(file.substring(SectionedCity.CLASSIC_LENGTH)).containsSubsequence("RUNS", "CHRN");
  }

  @Test
  void aFileWithoutTheSectionHasNoRun() throws IOException {
    assertThat(read(save(ExampleCity.VALUES)).run()).isNull();
  }

  @Test
  void keepsNoRunOfAnEarlierReadForAShortRun() throws IOException {
    RunState young =
        new RunState(
            1, RunStart.WEEKLY, 2, 0, 0, GameMode.CLASSIC, Set.of(), List.of(new RunYear(1, 2)));

    assertThat(read(save(ExampleCity.VALUES.withRun(young))).run()).isEqualTo(young);
  }

  @Test
  void aCityWithoutARunKeepsItsBytes() throws IOException {
    byte[] stored;
    try (InputStream in = getClass().getResourceAsStream("without-run.cty")) {
      stored = in.readAllBytes();
    }

    assertThat(save(ExampleCity.VALUES.withChronicle(ChronicleContent.EMPTY))).isEqualTo(stored);
  }
}
