package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MapStateTest {

  /**
   * Playtest commands and scenario files name the map views verbatim (AGENTS.md section 5.8), so a
   * renamed constant would break the files of the players.
   */
  @Test
  void keepsTheNamesThatPlaytestCommandsUse() {
    assertThat(MapState.values())
        .extracting(Enum::name)
        .containsExactly(
            "ALL",
            "RESIDENTIAL",
            "COMMERCIAL",
            "INDUSTRIAL",
            "TRANSPORT",
            "POPDEN_OVERLAY",
            "GROWTHRATE_OVERLAY",
            "LANDVALUE_OVERLAY",
            "LANDVALUE_CHANGE_OVERLAY",
            "CRIME_CHANGE_OVERLAY",
            "POLLUTION_CHANGE_OVERLAY",
            "CRIME_OVERLAY",
            "POLLUTE_OVERLAY",
            "TRAFFIC_OVERLAY",
            "POWER_OVERLAY",
            "FIRE_OVERLAY",
            "POLICE_OVERLAY",
            "DISTRICT_OVERLAY",
            "FILTER_OVERLAY");
  }
}
