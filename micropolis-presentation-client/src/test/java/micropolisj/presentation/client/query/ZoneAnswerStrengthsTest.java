package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.view.ZoneCause;
import micropolisj.gameplay.view.ZoneStrength;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The answer of a query tells what is good about the place, too. */
class ZoneAnswerStrengthsTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneStatus zone(List<ZoneCause> causes, ZoneStrength... strengths) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(10);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(14);
    zone.setGrowthRate(17);
    zone.setCauses(causes);
    zone.setStrengths(List.of(strengths));
    return zone;
  }

  private static ZoneAnswer answer(GameOptions options, ZoneStatus zone) {
    return ZoneAnswer.forZone(4, 5, zone, options);
  }

  @Test
  void namesTheStrengthsInWords() {
    assertThat(answer(GameOptions.defaults(), zone(List.of(), ZoneStrength.values())).strengths())
        .containsExactly(
            "Close to the city center.",
            "Water nearby raises the land value.",
            "Trees or parks nearby raise the land value.");
  }

  @Test
  void leavesOutTheStrengthsWithTheExplanationsSwitchedOff() {
    GameOptions off = GameOptions.defaults().withExplanations(false);

    assertThat(answer(off, zone(List.of(), ZoneStrength.WATER_NEARBY)).strengths()).isEmpty();
  }

  @Test
  void speaksTheStrengthsAfterTheCauses() {
    ZoneStatus zone = zone(List.of(ZoneCause.FEW_POLICE), ZoneStrength.CENTER_NEARBY);

    assertThat(answer(GameOptions.defaults(), zone).spoken())
        .endsWith("Build a police station nearby. Close to the city center.");
  }

  @Test
  void speaksTheStrengthsWhereNothingIsWrong() {
    ZoneStatus zone = zone(List.of(), ZoneStrength.CENTER_NEARBY, ZoneStrength.WATER_NEARBY);

    assertThat(answer(GameOptions.defaults(), zone).spoken())
        .endsWith(". Close to the city center. Water nearby raises the land value.");
  }
}
