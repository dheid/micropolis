package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.presentation.client.setting.GameOptions;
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

  private static ZoneAnswer answerFor(ZoneStatus zone) {
    return ZoneAnswer.forZone(4, 5, zone, GameOptions.defaults());
  }

  @Test
  void keepsTheRowOfThePlace() {
    assertThat(answerFor(industrialSlum()).y()).isEqualTo(5);
  }

  @Test
  void namesTheBuildingInTheTitle() {
    assertThat(answerFor(industrialSlum()).title()).isEqualTo("Industrial");
  }

  @Test
  void countsTheStepsOfEachLevelFromOne() {
    assertThat(answerFor(industrialSlum()).levels())
        .extracting(ZoneLevel::step)
        .containsExactly(3, 1, 4, 2, 2);
  }

  @Test
  void saysWhichLevelsAreBadWhenHigh() {
    assertThat(answerFor(industrialSlum()).levels())
        .extracting(level -> level.measure().worseWhenHigher())
        .containsExactly(false, false, true, true, false);
  }

  @Test
  void writesTheLevelsInWords() {
    assertThat(answerFor(industrialSlum()).levels())
        .extracting(ZoneLevel::value)
        .containsExactly("High", "Slum", "Dangerous", "Moderate", "Stable");
  }
}
