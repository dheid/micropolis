package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import micropolisj.gameplay.ZoneStatus;
import micropolisj.gameplay.view.ZoneCause;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ZoneAnswerExplanationTest {
  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  private static ZoneStatus zoneWith(ZoneCause... causes) {
    ZoneStatus zone = new ZoneStatus();
    zone.setBuilding(10);
    zone.setPopDensity(1);
    zone.setLandValue(5);
    zone.setCrimeLevel(9);
    zone.setPollution(14);
    zone.setGrowthRate(17);
    zone.setCauses(List.of(causes));
    return zone;
  }

  private static ZoneAnswer answer(GameOptions options, ZoneCause... causes) {
    return ZoneAnswer.forZone(4, 5, zoneWith(causes), options);
  }

  @Test
  void namesTheCauseInWords() {
    assertThat(answer(GameOptions.defaults(), ZoneCause.NO_POWER).explanations())
        .extracting(ZoneExplanation::cause)
        .containsExactly("No power reaches this zone.");
  }

  @Test
  void suggestsWhatToDoAboutTheCause() {
    assertThat(answer(GameOptions.defaults(), ZoneCause.FEW_POLICE).explanations())
        .extracting(ZoneExplanation::action)
        .containsExactly("Build a police station nearby.");
  }

  @Test
  void keepsTheCausesInTheirOrder() {
    assertThat(
            answer(GameOptions.defaults(), ZoneCause.NO_POWER, ZoneCause.HEAVY_TRAFFIC)
                .explanations())
        .extracting(ZoneExplanation::cause)
        .containsExactly("No power reaches this zone.", "The roads here are jammed.");
  }

  @Test
  void explainsNothingWhereNothingIsWrong() {
    assertThat(answer(GameOptions.defaults()).explanations()).isEmpty();
  }

  @Test
  void leavesOutTheExplanationsWhenTheyAreSwitchedOff() {
    GameOptions off = GameOptions.defaults().withExplanations(false);

    assertThat(answer(off, ZoneCause.NO_POWER).explanations()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(ZoneCause.class)
  void everyCauseComesWithAnAction(ZoneCause cause) {
    assertThat(answer(GameOptions.defaults(), cause).explanations())
        .allSatisfy(explanation ->
            assertThat(explanation.action()).isNotBlank().isNotEqualTo(cause.name()));
  }
}
