package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/**
 * What the bulldozer charges and asks when it is aimed at a tile of a zone other than its center.
 */
class BulldozerZoneAimCostTest {

  private static final int X = 30;
  private static final int Y = 30;

  private static City cityWithZone(MicropolisTool zone) {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, zone, X, Y);
    return city;
  }

  private static ToolStroke stroke(City city, int fromX, int fromY, int toX, int toY) {
    ToolStroke stroke = MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), fromX, fromY);
    stroke.dragTo(toX, toY);
    return stroke;
  }

  @Test
  void chargesOnceForAZoneThatAnAreaCoversWhole() {
    City city = cityWithZone(MicropolisTool.RESIDENTIAL);
    int before = city.getBudget().getTotalFunds();

    stroke(city, X - 1, Y - 1, X + 1, Y + 1).apply();

    assertThat(before - city.getBudget().getTotalFunds()).isEqualTo(1);
  }

  @Test
  void previewShowsTheCostOfTheWholeZoneFromAnEdgeTile() {
    City city = cityWithZone(MicropolisTool.RESIDENTIAL);

    ToolPreview preview = stroke(city, X, Y - 1, X, Y - 1).getPreview();

    assertThat(preview.getCost()).isEqualTo(1);
  }

  @Test
  void asksForConfirmationWhenAnEdgeTileIsAimedAtALargeBuilding() {
    City city = cityWithZone(MicropolisTool.POWERPLANT);

    assertThat(stroke(city, X + 2, Y, X + 2, Y).demolishesLargeBuilding()).isTrue();
  }
}
