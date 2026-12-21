package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.PORTBASE;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FloodlitTilesTest {
  private static final int AIRPORT_FIRST_TILE = PORTBASE + 16;
  private static final int AIRPORT_LAST_TILE = POWERPLANT - 6;

  @Test
  void aStadiumGivesAFloodlight() {
    assertThat(NightLights.kindOf(STADIUM, /* powered= */ false)).isEqualTo(LightKind.FLOODLIGHT);
  }

  @Test
  void aFullStadiumGivesAFloodlight() {
    assertThat(NightLights.kindOf(FULLSTADIUM, /* powered= */ false))
        .isEqualTo(LightKind.FLOODLIGHT);
  }

  @Test
  void aSeaportGivesAFloodlight() {
    assertThat(NightLights.kindOf(PORT, /* powered= */ false)).isEqualTo(LightKind.FLOODLIGHT);
  }

  @Test
  void anAirportGivesAFloodlight() {
    assertThat(NightLights.kindOf(AIRPORT, /* powered= */ false)).isEqualTo(LightKind.FLOODLIGHT);
  }

  @Test
  void theFirstTileOfTheAirportGivesNoLight() {
    assertThat(NightLights.kindOf(AIRPORT_FIRST_TILE, /* powered= */ false))
        .isEqualTo(LightKind.NONE);
  }

  @Test
  void theLastTileOfTheAirportGivesNoLight() {
    assertThat(NightLights.kindOf(AIRPORT_LAST_TILE, /* powered= */ false))
        .isEqualTo(LightKind.NONE);
  }

  @Test
  void aTileBesideTheCenterOfAStadiumGivesNoLight() {
    assertThat(NightLights.kindOf(STADIUM + 1, /* powered= */ false)).isEqualTo(LightKind.NONE);
  }

  @Test
  void aTileBesideTheCenterOfASeaportGivesNoLight() {
    assertThat(NightLights.kindOf(PORT - 1, /* powered= */ false)).isEqualTo(LightKind.NONE);
  }
}
