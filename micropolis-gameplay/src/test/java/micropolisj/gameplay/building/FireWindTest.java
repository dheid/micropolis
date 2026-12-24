package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule WIND_SPREADS_FIRE: fire jumps downwind twice as often and never upwind. */
class FireWindTest {

  private static final int X = 32;
  private static final int Y = 32;
  private static final int FIRE_VARIANTS = 4;
  private static final int WIND_EAST = 0;
  private static final int WIND_NORTH = 12;

  /** The first draw lets the fire act, then one draw each for north, east, south and west. */
  private static int neighborAfter(int time, boolean rule, int dx, int dy, int... draws) {
    CityParts parts = burning(new ScriptedDraws(draws), time, rule);
    parts.getMap().setTile(X + dx, Y + dy, HOUSE);
    new FireSpread(parts).burn(X, Y);
    return parts.getMap().getTile(X + dx, Y + dy);
  }

  private static CityParts burning(ScriptedDraws draws, int time, boolean rule) {
    CityParts parts = FlatParts.drawing(draws);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.WIND_SPREADS_FIRE, /* on= */ rule);
    FlatParts.atTime(parts, time);
    parts.getMap().setTile(X, Y, FIRE);
    return parts;
  }

  @Test
  void aDrawOfOneIgnitesTheDownwindNeighbor() {
    assertThat(neighborAfter(WIND_EAST, /* rule= */ true, 1, 0, 0, 1, 1, 1, 1))
        .isBetween((int) FIRE, FIRE + FIRE_VARIANTS - 1);
  }

  @Test
  void theUpwindNeighborNeverCatchesFire() {
    assertThat(neighborAfter(WIND_EAST, /* rule= */ true, -1, 0, 0, 1, 1, 1, 0))
        .isEqualTo((int) HOUSE);
  }

  @Test
  void aDrawOfOneSparesANeighborBesideTheWind() {
    assertThat(neighborAfter(WIND_EAST, /* rule= */ true, 0, -1, 0, 1, 1, 1, 1))
        .isEqualTo((int) HOUSE);
  }

  @Test
  void theDownwindSideTurnsWithTheMonth() {
    assertThat(neighborAfter(WIND_NORTH, /* rule= */ true, 0, -1, 0, 1, 1, 1, 1))
        .isBetween((int) FIRE, FIRE + FIRE_VARIANTS - 1);
  }

  @Test
  void withTheRuleOffTheUpwindNeighborCatchesFireAsInTheOriginal() {
    assertThat(neighborAfter(WIND_EAST, /* rule= */ false, -1, 0, 0, 1, 1, 1, 0))
        .isBetween((int) FIRE, FIRE + FIRE_VARIANTS - 1);
  }

  @Test
  void theRuleChangesNoDraw() {
    ScriptedDraws draws = new ScriptedDraws(0);
    new FireSpread(burning(draws, WIND_EAST, /* rule= */ true)).burn(X, Y);

    assertThat(draws.bounds()).isEqualTo(List.of(4, 8, 8, 8, 8, 11));
  }
}
