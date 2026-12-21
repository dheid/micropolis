package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule SEPARATE_SERVICE_PLOTS: a hospital and a church needed together take separate plots. */
class SeparateServicePlotsTest {

  private static final int MANY_SCANS = 5_000;

  private static CityParts cityNeedingHospitalAndChurch(long seed, boolean rule) {
    CityParts parts = ZoneTown.with(seed, RESCLR);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.SEPARATE_SERVICE_PLOTS, rule);
    parts.getCensus().add(CensusCounter.RESIDENTIAL_POPULATION, 512);
    parts.getCensus().assessNeeds();
    return parts;
  }

  private static void processUntilHospitalPlaced(CityParts parts) {
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && parts.getCensus().getNeedHospital() > 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }
  }

  @Test
  void hospitalIsBuiltWhenBothAreNeededAndTheRuleIsOn() {
    CityParts parts = cityNeedingHospitalAndChurch(36, /* rule= */ true);

    processUntilHospitalPlaced(parts);

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isEqualTo(HOSPITAL);
  }

  @Test
  void churchStaysNeededWhenBothAreNeededAndTheRuleIsOn() {
    CityParts parts = cityNeedingHospitalAndChurch(36, /* rule= */ true);

    processUntilHospitalPlaced(parts);

    assertThat(parts.getCensus().getNeedChurch()).isPositive();
  }

  @Test
  void churchIsBuiltWhenOnlyTheChurchIsNeededAndTheRuleIsOn() {
    CityParts parts = cityNeedingHospitalAndChurch(36, /* rule= */ true);
    parts.getCensus().setNeedHospital(0);

    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && parts.getCensus().getNeedChurch() > 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isEqualTo(CHURCH);
  }

  @Test
  void churchReplacesTheHospitalInTheSameStepWhenTheRuleIsOff() {
    CityParts parts = cityNeedingHospitalAndChurch(36, /* rule= */ false);

    processUntilHospitalPlaced(parts);

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isEqualTo(CHURCH);
  }
}
