package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The playtest scripts that build Berlin (docs/BERLIN.md). */
class BerlinScriptsTest {

  private static BerlinMap city;

  @BeforeAll
  static void playTheScripts() throws IOException {
    city = BerlinMap.play();
  }

  @Test
  void theScriptsPlayWithoutRejectedCommandsOrFindings() {
    assertThat(city.summary()).contains("\"rejected\":0", "\"findings\":[]");
  }

  @Test
  void noRoadRailOrPowerLineCrossesTheWallStrip() {
    assertThat(city.lines()).noneMatch(BerlinMap::isOnWallStrip);
  }

  @Test
  void eachHalfHasItsOwnConnectedNetwork() {
    assertThat(city.networks()).hasSize(2);
  }
}
