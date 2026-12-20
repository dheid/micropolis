package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The line of the card about the trips that arrive at a shop or a factory. */
class ZoneAnswerVisitsTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneAnswer answer(int visits) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(11);
    zone.setPopDensity(3);
    zone.setLandValue(5);
    zone.setCrimeLevel(12);
    zone.setPollution(14);
    zone.setGrowthRate(18);
    zone.setVisits(visits);
    return ZoneAnswer.forZone(4, 5, zone, GameOptions.defaults());
  }

  @ParameterizedTest
  @CsvSource({"1, None", "2, Few", "3, Some", "4, Many"})
  void writesTheVisitsInWords(int visits, String words) {
    assertThat(answer(visits).levels())
        .last()
        .isEqualTo(new ZoneLevel("Visits", words, visits, /* worseWhenHigher= */ false));
  }

  @Test
  void leavesOutTheVisitsWhereNoneAreRated() {
    assertThat(answer(0).levels()).extracting(ZoneLevel::label).doesNotContain("Visits");
  }

  @Test
  void readsTheVisitsToAScreenReader() {
    assertThat(answer(3).spoken()).endsWith("Growth: Stable, Visits: Some");
  }
}
