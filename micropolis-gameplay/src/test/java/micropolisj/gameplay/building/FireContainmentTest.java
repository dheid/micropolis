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

/** The rule FIRE_CONTAINMENT: a well covered fire jumps to a neighbor only half as often. */
class FireContainmentTest {

  private static final int X = 32;
  private static final int Y = 32;
  private static final int GOOD = 101;
  private static final int NOT_GOOD_ENOUGH = 100;
  private static final int FIRE_VARIANTS = 4;

  /** One step, the first neighbor picked, then nothing else picked, no burn-out. */
  private static final int[] PICKS_NORTH = {0, 0};

  private static CityParts burningWithCoverage(ScriptedDraws draws, int coverage, boolean rule) {
    CityParts parts = FlatParts.drawing(draws);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.FIRE_CONTAINMENT, /* on= */ rule);
    parts.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);
    parts.getSettings().switchRule(CityRule.WIND_SPREADS_FIRE, /* on= */ false);
    parts.getMap().setTile(X, Y, FIRE);
    parts.getMap().setTile(X, Y - 1, HOUSE);
    parts.getScans().getFireCoverage().addStation(X, Y, coverage);
    parts.getScans().spreadFireCoverage();
    return parts;
  }

  private static int northNeighborAfter(int[] script, int coverage, boolean rule) {
    CityParts parts = burningWithCoverage(new ScriptedDraws(script), coverage, rule);
    new FireSpread(parts).burn(X, Y);
    return parts.getMap().getTile(X, Y - 1);
  }

  @Test
  void aSecondDrawOfOneSparesTheNeighborOfAWellCoveredFire() {
    assertThat(northNeighborAfter(new int[] {0, 0, 1}, GOOD, /* rule= */ true))
        .isEqualTo((int) HOUSE);
  }

  @Test
  void aSecondDrawOfZeroLetsTheNeighborOfAWellCoveredFireBurn() {
    assertThat(northNeighborAfter(new int[] {0, 0, 0}, GOOD, /* rule= */ true))
        .isBetween((int) FIRE, FIRE + FIRE_VARIANTS - 1);
  }

  @Test
  void aCoverageOfOneHundredDrawsNoSecondNumber() {
    ScriptedDraws scripted = new ScriptedDraws(PICKS_NORTH);
    new FireSpread(burningWithCoverage(scripted, NOT_GOOD_ENOUGH, /* rule= */ true)).burn(X, Y);

    assertThat(scripted.bounds()).isEqualTo(List.of(4, 8, 4, 8, 8, 8, 3));
  }

  @Test
  void withTheRuleOffTheDrawsAreThoseOfTheOriginal() {
    ScriptedDraws scripted = new ScriptedDraws(PICKS_NORTH);
    new FireSpread(burningWithCoverage(scripted, GOOD, /* rule= */ false)).burn(X, Y);

    assertThat(scripted.bounds()).isEqualTo(List.of(4, 8, 4, 8, 8, 8, 2));
  }

  @Test
  void withTheRuleOnAWellCoveredFireDrawsTheSecondNumberOnlyAfterAPick() {
    ScriptedDraws scripted = new ScriptedDraws(0, 0, 0);
    new FireSpread(burningWithCoverage(scripted, GOOD, /* rule= */ true)).burn(X, Y);

    assertThat(scripted.bounds()).isEqualTo(List.of(4, 8, 2, 4, 8, 8, 8, 2));
  }
}
