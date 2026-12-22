package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The rule INDUSTRIAL_CLUSTERS: the place of a factory is better beside other factories. */
class IndustrialClusterTest {

  private static final int X = 40;
  private static final int Y = 40;

  private static CityParts city(GameMode mode, boolean rule) {
    CityParts parts = TownFixture.flatParts(5);
    parts.getSettings().setMode(mode);
    parts.getSettings().switchRule(CityRule.INDUSTRIAL_CLUSTERS, rule);
    return parts;
  }

  /** The score of a zone at {@link #X}, {@link #Y} with zones of one kind around it. */
  private static int score(CityParts parts, char kind, int... offsets) {
    for (int i = 0; i < offsets.length; i += 2) {
      ZoneTown.set(parts.getMap(), X + offsets[i], Y + offsets[i + 1], kind);
    }
    return new IndustrialZone(parts).clustered(0, X, Y);
  }

  @ParameterizedTest
  @CsvSource({"-4, 0, 50", "4, 4, 50", "-5, 0, 0", "0, 5, 0"})
  void countsNeighborsUpToFourTilesAway(int dx, int dy, int raise) {
    assertThat(score(city(GameMode.MODERN, /* rule= */ true), IZB, dx, dy)).isEqualTo(raise);
  }

  @Test
  void raisesTheScoreByFiftyForEachOfThreeNeighbors() {
    assertThat(score(city(GameMode.MODERN, /* rule= */ true), IZB, -3, 0, 3, 0, 0, 3))
        .isEqualTo(150);
  }

  @Test
  void raisesTheScoreOfAFullParkByFourHundred() {
    CityParts parts = city(GameMode.MODERN, /* rule= */ true);

    assertThat(score(parts, IZB, -3, -3, 0, -3, 3, -3, -3, 0, 3, 0, -3, 3, 0, 3, 3, 3))
        .isEqualTo(400);
  }

  @ParameterizedTest
  @CsvSource({"RESIDENTIAL", "COMMERCIAL"})
  void doesNotCountOtherZones(String kind) {
    char center = "RESIDENTIAL".equals(kind) ? RZB : CZB;

    assertThat(score(city(GameMode.MODERN, /* rule= */ true), center, -3, 0, 3, 0)).isZero();
  }

  @ParameterizedTest
  @CsvSource({"MODERN, false", "CLASSIC, true"})
  void keepsTheScoreWithoutTheRule(GameMode mode, boolean rule) {
    assertThat(score(city(mode, rule), IZB, -3, 0, 3, 0)).isZero();
  }

  @Test
  void countsNothingOutsideTheMap() {
    CityParts parts = city(GameMode.MODERN, /* rule= */ true);
    ZoneTown.set(parts.getMap(), 4, 1, IZB);

    assertThat(new IndustrialZone(parts).clustered(0, 1, 1)).isEqualTo(50);
  }
}
