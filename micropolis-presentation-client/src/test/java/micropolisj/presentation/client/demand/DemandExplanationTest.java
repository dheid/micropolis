package micropolisj.presentation.client.demand;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import micropolisj.gameplay.view.DemandBrake;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DemandExplanationTest {
  private static final String TODAY = "Residential: -5, Commercial: 3, Industrial: 0";

  private static String text(DemandBrake residential, boolean isModern) {
    return DemandExplanation.from(
            new BrakedDemand(residential, DemandBrake.NONE, DemandBrake.NONE), isModern)
        .text(Locale.ENGLISH);
  }

  @Test
  void namesTheCauseAndTheRemedyOfABrake() {
    assertThat(text(DemandBrake.FEW_JOBS, /* isModern= */ true))
        .startsWith("Residential: -5. Few jobs: zone commerce or industry.\nCommercial: 3\n");
  }

  @Test
  void saysOnlyThatARecoveringDemandRecovers() {
    assertThat(text(DemandBrake.RECOVERING, /* isModern= */ true))
        .startsWith("Residential: -5. The demand is recovering.\n");
  }

  @Test
  void tellsTheLineOfTodayWithoutABrake() {
    assertThat(text(DemandBrake.NONE, /* isModern= */ true)).isEqualTo(TODAY);
  }

  @Test
  void tellsTheLineOfTodayForAClassicCity() {
    assertThat(text(DemandBrake.FEW_JOBS, /* isModern= */ false)).isEqualTo(TODAY);
  }

  @Test
  void givesEachZoneItsOwnBrake() {
    DemandExplanation explanation =
        DemandExplanation.from(
            new BrakedDemand(DemandBrake.NONE, DemandBrake.FEW_CUSTOMERS, DemandBrake.HIGH_TAXES),
            /* isModern= */ true);

    assertThat(explanation.text(Locale.ENGLISH))
        .isEqualTo(
            "Residential: -5\nCommercial: 3. Few customers: zone housing.\n"
                + "Industrial: 0. High taxes: lower the tax rate.");
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "NONE")
  void explainsEveryBrake(DemandBrake brake) {
    assertThat(text(brake, /* isModern= */ true)).containsPattern("Residential: -5\\. \\S.+\\.\n");
  }

  @Test
  void isExplainingWithABrakeInAModernCity() {
    assertThat(
            DemandExplanation.from(
                    new BrakedDemand(DemandBrake.NONE, DemandBrake.NONE, DemandBrake.FEW_WORKERS),
                    /* isModern= */ true)
                .isExplaining())
        .isTrue();
  }

  @Test
  void hasNothingToExplainInAClassicCity() {
    assertThat(
            DemandExplanation.from(
                    new BrakedDemand(DemandBrake.FEW_JOBS, DemandBrake.NONE, DemandBrake.NONE),
                    /* isModern= */ false)
                .isExplaining())
        .isFalse();
  }
}
