package micropolisj.gameplay.tool;

import static micropolisj.gameplay.statistics.ChronicleEvent.CITY;
import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.LandmarkTiles;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** A city places one landmark for each class that it has reached (#265). */
class LandmarkToolTest {

  private static final int X = 10;
  private static final int Y = 10;

  private final EarnedLandmarks town = new EarnedLandmarks(TOWN);

  @Test
  void placesTheFirstLandmarkOfATown() {
    town.place(X, Y);

    assertThat(town.tileAt(X, Y)).isEqualTo(LandmarkTiles.FOUNDERS_STATUE);
  }

  @Test
  void costsNothing() {
    int funds = town.getCity().getBudget().getTotalFunds();
    town.place(X, Y);

    assertThat(town.getCity().getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void placesEachLandmarkOnce() {
    town.place(X, Y);

    assertThat(town.place(X + 5, Y)).isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void placesTheNextLandmarkWithTheNextClass() {
    town.place(X, Y);
    town.reach(CITY);
    town.place(X + 5, Y);

    assertThat(town.tileAt(X + 5, Y)).isEqualTo(LandmarkTiles.GRAND_FOUNTAIN);
  }

  @Test
  void givesABulldozedLandmarkBack() {
    town.place(X, Y);
    TownFixture.build(town.getCity(), MicropolisTool.BULLDOZER, X, Y);
    town.place(X + 5, Y);

    assertThat(town.tileAt(X + 5, Y)).isEqualTo(LandmarkTiles.FOUNDERS_STATUE);
  }

  @Test
  void showsInThePreviewWhatItPlaces() {
    assertThat(town.preview(X, Y).getTile(X, Y)).isEqualTo(LandmarkTiles.FOUNDERS_STATUE);
  }

  @Test
  void placesOneLandmarkPerStrokeWhereTheDragEnds() {
    town.reach(CITY);
    ToolStroke stroke = MicropolisTool.LANDMARK.beginStroke(town.getCity().getToolTarget(), X, Y);
    stroke.dragTo(X + 3, Y);
    stroke.apply();

    assertThat(town.getCity().getCityMap().getTiles()[Y])
        .containsOnlyOnce(LandmarkTiles.FOUNDERS_STATUE)
        .doesNotContain(LandmarkTiles.GRAND_FOUNTAIN);
  }
}
