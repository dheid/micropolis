package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The playtest scripts that build Berlin (docs/BERLIN.md). */
class BerlinScriptsTest {

  private static final String NETWORK = "1990-network.jsonl";

  private static BerlinMap network;
  private static BerlinMap city;

  @BeforeAll
  static void playTheScripts() throws IOException {
    network = BerlinSession.play(NETWORK);
    city = BerlinSession.play(NETWORK, "1990-west.jsonl");
  }

  @Test
  void theScriptsPlayWithoutRejectedCommandsOrFindings() {
    assertThat(city.summary()).contains("\"rejected\":0", "\"findings\":[]");
  }

  @Test
  void nothingIsBuiltOnTheWallStrip() {
    assertThat(city.tilesWith(BerlinMap.BUILT_SYMBOLS)).noneMatch(WallStrip::contains);
  }

  @Test
  void eachHalfHasItsOwnConnectedNetwork() {
    assertThat(BerlinNetworks.groupsOf(network.tilesWith(BerlinMap.LINE_SYMBOLS))).hasSize(2);
  }

  @Test
  void everyZoneHasARoad() {
    assertThat(city.zonesWithoutRoad()).isEmpty();
  }

  @Test
  void everyZoneHasPower() {
    assertThat(city.zonesWithoutPower()).isEmpty();
  }

  @Test
  void peopleMoveIn() {
    assertThat(city.population()).isPositive();
  }
}
