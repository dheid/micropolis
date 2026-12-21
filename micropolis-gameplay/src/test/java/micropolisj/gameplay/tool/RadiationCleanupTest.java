package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RADTILE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule RADIATION_CLEANUP: the bulldozer clears a radioactive tile for 100. */
class RadiationCleanupTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int DECONTAMINATION_COST = 100;

  private static City contaminatedCity(boolean rule, int funds, int tiles) {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.RADIATION_CLEANUP, /* on= */ rule);
    City city = new City(parts);
    city.getBudget().setTotalFunds(funds);
    for (int i = 0; i < tiles; i++) {
      city.getCityMap().setTile(X + i, Y, RADTILE);
    }
    return city;
  }

  private static ToolStroke dragOver(City city, int tiles) {
    ToolStroke stroke = MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), X, Y);
    stroke.dragTo(X + tiles - 1, Y);
    return stroke;
  }

  @Test
  void clearsTheTileToDirt() {
    City city = contaminatedCity(/* rule= */ true, 500, 1);

    dragOver(city, 1).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void chargesTheDecontamination() {
    City city = contaminatedCity(/* rule= */ true, 500, 1);

    dragOver(city, 1).apply();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(500 - DECONTAMINATION_COST);
  }

  @Test
  void previewShowsTheCost() {
    City city = contaminatedCity(/* rule= */ true, 500, 1);

    assertThat(dragOver(city, 1).getPreview().getCost()).isEqualTo(DECONTAMINATION_COST);
  }

  @Test
  void aStrokeThePlayerCannotAffordIsRefused() {
    City city = contaminatedCity(/* rule= */ true, 250, 3);

    assertThat(dragOver(city, 3).apply()).isEqualTo(ToolResult.INSUFFICIENT_FUNDS);
  }

  @Test
  void aStrokeThePlayerCannotAffordIsNotAppliedInPart() {
    City city = contaminatedCity(/* rule= */ true, 250, 3);

    dragOver(city, 3).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(RADTILE);
  }

  @Test
  void withTheRuleOffTheTileStays() {
    City city = contaminatedCity(/* rule= */ false, 500, 1);

    dragOver(city, 1).apply();

    assertThat(city.getCityMap().getTile(X, Y)).isEqualTo(RADTILE);
  }

  @Test
  void withTheRuleOffTheFundsStay() {
    City city = contaminatedCity(/* rule= */ false, 500, 1);

    dragOver(city, 1).apply();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(500);
  }
}
