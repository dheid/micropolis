package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.budgetSection;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The section of a city file that keeps the running tax year of the budget. */
class BudgetSectionTest {

  /** A tax year in the middle of the year. */
  private static final TaxYear BOOKED = new TaxYear(4800, -960, -480, -240, -150, 9, 20, 700, 600);

  @TempDir private Path dir;

  private Path written(byte[] content) throws IOException {
    return Files.write(dir.resolve("city.cty"), content);
  }

  private static CityRecord read(Path file) throws IOException {
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History());
  }

  @Test
  void readsBackTheTaxYearItWrites() throws IOException {
    CityRecord booked = ExampleCity.VALUES.withTaxYear(BOOKED);
    Path file =
        written(CityFile.toBytes(booked, new History(), new char[HEIGHT][WIDTH], (x, y) -> false));

    assertThat(read(file)).isEqualTo(booked);
  }

  @Test
  void readsATaxYearThatANewerGameExtended() throws IOException {
    Path file =
        written(sectioned(1, budgetSection(40, 4800, -960, -480, -240, -150, 9, 20, 700, 600, 1)));

    assertThat(read(file).taxYear()).isEqualTo(BOOKED);
  }

  @Test
  void startsAnUnbookedYearWithoutABudgetSection() throws IOException {
    Path file = written(sectioned(1, new byte[0]));

    assertThat(read(file).taxYear()).isEqualTo(TaxYear.unbooked(9));
  }

  @Test
  void rejectsATooShortBudgetSection() throws IOException {
    Path file = written(sectioned(1, budgetSection(8, 4800, -960)));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }
}
