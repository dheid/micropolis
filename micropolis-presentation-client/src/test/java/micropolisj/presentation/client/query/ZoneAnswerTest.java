package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ZoneAnswerTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneStatus industrialSlum() {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(12);
    zone.setPopDensity(3);
    zone.setLandValue(5);
    zone.setCrimeLevel(12);
    zone.setPollution(14);
    zone.setGrowthRate(18);
    return zone;
  }

  @Test
  void keepsTheRowOfThePlace() {
    assertThat(ZoneAnswer.forZone(4, 5, industrialSlum()).y()).isEqualTo(5);
  }

  @Test
  void namesTheBuildingInTheTitle() {
    assertThat(ZoneAnswer.forZone(4, 5, industrialSlum()).title()).isEqualTo("Industrial");
  }

  @Test
  void countsTheStepsOfEachLevelFromOne() {
    assertThat(ZoneAnswer.forZone(4, 5, industrialSlum()).levels())
        .extracting(ZoneLevel::step)
        .containsExactly(3, 1, 4, 2, 2);
  }

  @Test
  void saysWhichLevelsAreBadWhenHigh() {
    assertThat(ZoneAnswer.forZone(4, 5, industrialSlum()).levels())
        .extracting(ZoneLevel::worseWhenHigher)
        .containsExactly(false, false, true, true, false);
  }

  @Test
  void writesTheLevelsInWords() {
    assertThat(ZoneAnswer.forZone(4, 5, industrialSlum()).levels())
        .extracting(ZoneLevel::value)
        .containsExactly("High", "Slum", "Dangerous", "Moderate", "Stable");
  }
}
