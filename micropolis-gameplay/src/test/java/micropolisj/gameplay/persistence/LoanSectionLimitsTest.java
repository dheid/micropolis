package micropolisj.gameplay.persistence;

import static micropolisj.gameplay.persistence.SectionedCity.HEIGHT;
import static micropolisj.gameplay.persistence.SectionedCity.WIDTH;
import static micropolisj.gameplay.persistence.SectionedCity.section;
import static micropolisj.gameplay.persistence.SectionedCity.sectioned;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.statistics.History;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** How the loader treats the section of the loan, which comes from an untrusted file. */
class LoanSectionLimitsTest {

  @TempDir private Path dir;

  private LoanBalance read(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("city.cty"), content);
    return CityFile.read(file, new char[HEIGHT][WIDTH], new History()).loan();
  }

  private static byte[] loanSection(int... values) throws IOException {
    ByteBuffer content = ByteBuffer.allocate(values.length * Integer.BYTES);
    content.asIntBuffer().put(values);
    return sectioned(1, section("LOAN", content.capacity(), content.array()));
  }

  @Test
  void rejectsATooShortSection() throws IOException {
    byte[] file = sectioned(1, section("LOAN", 4, new byte[4]));

    assertThatThrownBy(() -> read(file)).isInstanceOf(CityFileFormatException.class);
  }

  @Test
  void loadsANegativeDebtAsNone() throws IOException {
    assertThat(read(loanSection(-5, -7))).isEqualTo(LoanBalance.NONE);
  }

  @Test
  void limitsTheDebtToTheMaximum() throws IOException {
    assertThat(read(loanSection(Integer.MAX_VALUE, 0)).debt()).isEqualTo(CityLoan.MAXIMUM_DEBT);
  }

  @Test
  void limitsTheAccruedInterestToTheMaximumDebtInEveryWeek() throws IOException {
    assertThat(read(loanSection(0, Integer.MAX_VALUE)).accruedInterest())
        .isEqualTo(CityLoan.MAXIMUM_DEBT * 48);
  }

  @Test
  void readsTheFirstTwoValuesOfASectionThatANewerGameExtended() throws IOException {
    assertThat(read(loanSection(3_000, 60_000, 1, 2))).isEqualTo(new LoanBalance(3_000, 60_000));
  }
}
