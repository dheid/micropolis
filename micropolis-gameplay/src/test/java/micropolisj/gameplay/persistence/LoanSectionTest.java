package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The section of a city file that keeps the loan of the modern mode. */
class LoanSectionTest {

  private static final LoanBalance OWING = new LoanBalance(3_000, 60_000);

  @TempDir private Path dir;

  private LoanBalance read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History()).loan();
  }

  private static byte[] save(CityRecord city) throws IOException {
    return CityFile.toBytes(city, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  @Test
  void readsBackTheLoanItWrites() throws IOException {
    CityRecord modern = ExampleCity.VALUES.withMode(GameMode.MODERN).withLoan(OWING);

    assertThat(read(save(modern))).isEqualTo(OWING);
  }

  @Test
  void readsBackTheLoanOfAClassicCity() throws IOException {
    assertThat(read(save(ExampleCity.VALUES.withLoan(OWING)))).isEqualTo(OWING);
  }

  @Test
  void writesNoSectionForACityWithoutALoan() throws IOException {
    assertThat(new String(save(ExampleCity.VALUES), StandardCharsets.ISO_8859_1))
        .doesNotContain("LOAN");
  }

  @Test
  void aFileWithoutTheSectionOwesNothing() throws IOException {
    assertThat(read(sectioned(1, new byte[0]))).isEqualTo(LoanBalance.NONE);
  }
}
