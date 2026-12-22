package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule PROTECTED_REACTORS: a well covered nuclear plant does not melt down by chance. */
class ProtectedReactorsTest {

  private static final int X = 32;
  private static final int Y = 32;
  private static final int GOOD = 101;
  private static final int NOT_GOOD_ENOUGH = 100;
  private static final int MELTDOWN_BOUND = 30_001; // easy level odds + 1

  private static CityParts processedPlant(ScriptedDraws draws, int coverage, boolean rule) {
    CityParts parts = FlatParts.drawing(draws);
    parts.getSettings().toggleDisasters();
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.PROTECTED_REACTORS, /* on= */ rule);
    parts.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);
    parts.getMap().setTile(X, Y, NUCLEAR);
    parts.getScans().getFireCoverage().addStation(X, Y, coverage);
    parts.getScans().spreadFireCoverage();
    new NuclearPowerPlant(parts).processTile(X, Y);
    return parts;
  }

  private static int plantsStanding(CityParts parts) {
    return parts.getCensus().get(CensusCounter.NUCLEAR_PLANT);
  }

  @Test
  void aWellCoveredPlantDoesNotMeltDownEvenIfTheDrawIsZero() {
    assertThat(plantsStanding(processedPlant(new ScriptedDraws(0), GOOD, /* rule= */ true)))
        .isEqualTo(1);
  }

  @Test
  void aWellCoveredPlantMakesNoDrawToMeltDown() {
    ScriptedDraws draws = new ScriptedDraws(0);
    processedPlant(draws, GOOD, /* rule= */ true);

    assertThat(draws.bounds()).doesNotContain(MELTDOWN_BOUND);
  }

  @Test
  void aCoverageOfOneHundredLeavesItToTheDraw() {
    assertThat(
            plantsStanding(processedPlant(new ScriptedDraws(0), NOT_GOOD_ENOUGH, /* rule= */ true)))
        .isZero();
  }

  @Test
  void withTheRuleOffTheDrawDecidesDespiteGoodCoverage() {
    assertThat(plantsStanding(processedPlant(new ScriptedDraws(0), GOOD, /* rule= */ false)))
        .isZero();
  }

  @Test
  void withTheRuleOffTheMeltdownDrawIsMade() {
    ScriptedDraws draws = new ScriptedDraws(0);
    processedPlant(draws, GOOD, /* rule= */ false);

    assertThat(draws.bounds()).contains(MELTDOWN_BOUND);
  }
}
