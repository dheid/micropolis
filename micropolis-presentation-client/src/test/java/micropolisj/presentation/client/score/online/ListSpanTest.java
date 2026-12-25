package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ListSpanTest {

  /** A Friday that still belongs to the last week of 2026. */
  private static final LocalDate NEW_YEAR = LocalDate.of(2027, 1, 1);

  @Test
  void namesAllTime() {
    assertThat(ListSpan.ALL.pathPart(NEW_YEAR)).isEqualTo("all");
  }

  @Test
  void namesTheQuarterOfTheDay() {
    assertThat(ListSpan.QUARTER.pathPart(NEW_YEAR)).isEqualTo("2027-q1");
  }

  @Test
  void namesTheIsoWeekOfTheDay() {
    assertThat(ListSpan.WEEK.pathPart(NEW_YEAR)).isEqualTo("2026-w53");
  }
}
