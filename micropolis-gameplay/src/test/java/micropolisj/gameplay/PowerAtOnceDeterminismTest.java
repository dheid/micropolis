package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The scan after an action depends on the map only, so the same seed and actions give one city. */
class PowerAtOnceDeterminismTest {
  private static final long SEED = 7;
  private static final int TICKS = 10_000;

  /** The town of the fixture, built and played with the rule on, as a hash of its tiles. */
  private static int playedTownTiles() {
    CityParts parts = TownFixture.flatParts(SEED);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, /* on= */ true);
    City city = TownFixture.buildTown(new City(parts));
    TownFixture.tick(city, TICKS);
    return Arrays.deepHashCode(city.getCityMap().getTiles());
  }

  @Test
  void sameSeedAndActionsGiveTheSameTiles() {
    assertThat(playedTownTiles()).isEqualTo(playedTownTiles());
  }
}
