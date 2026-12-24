package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.WOODS2;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The land value beside a fountain of the park tool, which counts like a lawn (#1397). */
class FountainLandValueScanTest {

  private static final int X = 32;
  private static final int Y = 32;

  /** The land value at one tile of a fresh city after two scans; the tile is the only one built. */
  private static int landValueBeside(char tile, GameMode mode, CityRule... switchedOff) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    city.getSettings().setMode(mode);
    for (CityRule rule : switchedOff) {
      city.getSettings().switchRule(rule, /* on= */ false);
    }
    PollutionLandValueScan scan =
        new PollutionLandValueScan(
            parts.getMap(),
            new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            city.getRandom(),
            city.getSettings());
    OverlayGrid crime =
        new OverlayGrid(parts.getMap().getWidth(), parts.getMap().getHeight(), OverlayGrid.HALF);
    // A house makes the block developed, so that its land value is rated; the tile under test is
    // the only other thing in it.
    parts.getMap().setTile(X + 1, Y + 1, HOUSE);
    parts.getMap().setTile(X, Y, tile);
    scan.scan(crime, 0);
    scan.scan(crime, 0);
    return scan.getLandValue().valueAt(X, Y);
  }

  @Test
  void aFountainRaisesTheLandValueLikeAWood() {
    assertThat(landValueBeside(FOUNTAIN, GameMode.MODERN))
        .isEqualTo(landValueBeside(WOODS2, GameMode.MODERN));
  }

  @Test
  void withTheRuleOffAFountainValuesLikeBareLand() {
    assertThat(landValueBeside(FOUNTAIN, GameMode.MODERN, CityRule.FOUNTAINS_ARE_GREEN))
        .isEqualTo(landValueBeside(DIRT, GameMode.MODERN, CityRule.FOUNTAINS_ARE_GREEN));
  }

  @Test
  void inTheClassicModeAFountainValuesLikeBareLand() {
    assertThat(landValueBeside(FOUNTAIN, GameMode.CLASSIC))
        .isEqualTo(landValueBeside(DIRT, GameMode.CLASSIC));
  }
}
