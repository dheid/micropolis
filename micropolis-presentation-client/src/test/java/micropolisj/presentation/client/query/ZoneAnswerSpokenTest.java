package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.view.ZoneCause;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The answer of a query as one text, for a screen reader that cannot see the card. */
class ZoneAnswerSpokenTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneStatus industrialSlum(List<ZoneCause> causes) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(12);
    zone.setPopDensity(3);
    zone.setLandValue(5);
    zone.setCrimeLevel(12);
    zone.setPollution(14);
    zone.setGrowthRate(18);
    zone.setCauses(causes);
    return zone;
  }

  private static ZoneAnswer answer(List<ZoneCause> causes) {
    return ZoneAnswer.forZone(4, 5, industrialSlum(causes), GameOptions.defaults());
  }

  @Test
  void namesTheBuildingAndEveryLevel() {
    assertThat(answer(List.of()).spoken())
        .isEqualTo(
            "Industrial. Density: High, Value: Slum, Crime: Dangerous, Pollution: Moderate,"
                + " Growth: Stable");
  }

  @Test
  void addsTheCausesWithWhatToDoAboutThem() {
    assertThat(answer(List.of(ZoneCause.NO_POWER)).spoken())
        .endsWith(
            "Growth: Stable. No power reaches this zone. Connect it to a power plant with power"
                + " lines, and build another plant if the city runs short of power.");
  }
}
