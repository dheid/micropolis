package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The line of the card about the traffic on a road. */
class ZoneAnswerTrafficTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneAnswer answer(int traffic) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(7);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(13);
    zone.setGrowthRate(18);
    zone.setTraffic(traffic);
    return ZoneAnswer.forZone(4, 5, zone, GameOptions.defaults());
  }

  @ParameterizedTest
  @CsvSource({"1, None", "2, Light", "3, Heavy", "4, Jammed"})
  void writesTheTrafficInWords(int traffic, String words) {
    assertThat(answer(traffic).levels())
        .last()
        .isEqualTo(new ZoneLevel("Traffic", words, traffic, /* worseWhenHigher= */ true));
  }

  @Test
  void leavesOutTheTrafficWhereNoneIsRated() {
    assertThat(answer(0).levels()).extracting(ZoneLevel::label).doesNotContain("Traffic");
  }

  @Test
  void readsTheTrafficToAScreenReader() {
    assertThat(answer(3).spoken()).endsWith("Growth: Stable, Traffic: Heavy");
  }
}
