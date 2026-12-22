package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.view.DemandBrake;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ZoneDemandTest {

  @ParameterizedTest
  @CsvSource({
    "RESIDENTIAL, -300, 0.8, 0, FEW_JOBS",
    "COMMERCIAL, -300, 0.8, 0, FEW_CUSTOMERS",
    "INDUSTRIAL, -300, 0.8, 0, FEW_WORKERS",
    "INDUSTRIAL, -100, 1.1, -150, HIGH_TAXES",
    "RESIDENTIAL, -200, 0.9, -150, HIGH_TAXES",
    "RESIDENTIAL, -200, 0.5, -150, FEW_JOBS",
    "RESIDENTIAL, -200, 0.75, -150, FEW_JOBS",
    "RESIDENTIAL, -1900, 1.25, 30, RECOVERING",
    "RESIDENTIAL, -100, 1.5, -40, RECOVERING",
    "RESIDENTIAL, 0, 1.5, -40, NONE",
    "RESIDENTIAL, -100, 1.0, 0, NONE",
    "RESIDENTIAL, 1, 0.5, -150, NONE"
  })
  void namesTheStrongestBrake(
      ZoneDemand zone, int valve, double ratio, int taxBonus, DemandBrake brake) {
    assertThat(zone.brake(valve, /* capped= */ false, new ValvePush(ratio, taxBonus)))
        .isEqualTo(brake);
  }

  @ParameterizedTest
  @CsvSource({
    "RESIDENTIAL, 0, MISSING_STADIUM",
    "COMMERCIAL, -1000, MISSING_AIRPORT",
    "INDUSTRIAL, 0, MISSING_SEAPORT"
  })
  void theMissingBuildingComesFirst(ZoneDemand zone, int valve, DemandBrake brake) {
    assertThat(zone.brake(valve, /* capped= */ true, new ValvePush(1.5, 0))).isEqualTo(brake);
  }
}
