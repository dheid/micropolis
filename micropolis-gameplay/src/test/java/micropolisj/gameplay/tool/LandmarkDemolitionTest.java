package micropolisj.gameplay.tool;

import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A stroke says that it takes a landmark away, so that the player is asked first (#265). */
class LandmarkDemolitionTest {

  private static final int X = 10;
  private static final int Y = 10;

  private final EarnedLandmarks town = new EarnedLandmarks(TOWN);

  LandmarkDemolitionTest() {
    town.place(X, Y);
  }

  private ToolStroke stroke(MicropolisTool tool, int fromX, int toX) {
    ToolStroke stroke = tool.beginStroke(town.getCity().getToolTarget(), fromX, Y);
    stroke.dragTo(toX, Y);
    return stroke;
  }

  @Test
  void isReportedForTheBulldozerOnALandmark() {
    assertThat(stroke(MicropolisTool.BULLDOZER, X, X).demolishesLandmark()).isTrue();
  }

  @Test
  void isReportedForALandmarkWithinTheStroke() {
    assertThat(stroke(MicropolisTool.BULLDOZER, X - 3, X + 3).demolishesLandmark()).isTrue();
  }

  @Test
  void isNotReportedBesideALandmark() {
    assertThat(stroke(MicropolisTool.BULLDOZER, X + 1, X + 3).demolishesLandmark()).isFalse();
  }

  @Test
  void isNotReportedForAStrokeBeyondTheMap() {
    assertThat(stroke(MicropolisTool.BULLDOZER, -3, 2).demolishesLandmark()).isFalse();
  }

  @Test
  void isNotReportedForAToolThatCannotTakeItAway() {
    assertThat(stroke(MicropolisTool.ROADS, X, X).demolishesLandmark()).isFalse();
  }
}
