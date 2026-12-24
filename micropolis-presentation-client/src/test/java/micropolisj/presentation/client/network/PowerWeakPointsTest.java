package micropolisj.presentation.client.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The power lines on which several zones depend alone. The plants cover the columns 1 to 4. */
class PowerWeakPointsTest {
  private static final int ROW = 5;

  private static PowerMap plantOnTheLeft() {
    return new PowerMap(40, 20).plant(2, ROW);
  }

  private static List<WeakSection> weakSections(PowerMap map) {
    return NetworkWeakPoints.ofPower().find(map);
  }

  private static WeakSection section(int zones, int fromX, int toX) {
    return new WeakSection(
        zones, IntStream.rangeClosed(fromX, toX).mapToObj(x -> new CityLocation(x, ROW)).toList());
  }

  @Test
  void reportsEveryTileOfTheOnlyLineToFourZones() {
    PowerMap map = plantOnTheLeft().wire(5, ROW, 9, ROW).zones(4, 11, ROW);

    assertThat(weakSections(map)).containsExactly(section(4, 5, 9));
  }

  @Test
  void reportsNothingWithASecondLine() {
    PowerMap map =
        plantOnTheLeft()
            .wire(5, ROW - 1, 9, ROW - 1)
            .wire(5, ROW + 1, 9, ROW + 1)
            .zones(4, 11, ROW);

    assertThat(weakSections(map)).isEmpty();
  }

  @Test
  void ignoresALineToTwoZones() {
    PowerMap map = plantOnTheLeft().wire(5, ROW, 9, ROW).zones(2, 11, ROW);

    assertThat(weakSections(map)).isEmpty();
  }

  @Test
  void reportsOnlyTheBranchThatLeavesALoop() {
    PowerMap map =
        plantOnTheLeft()
            .wire(5, ROW - 1, 9, ROW - 1)
            .wire(5, ROW + 1, 9, ROW + 1)
            .wire(9, ROW - 1, 9, ROW + 1)
            .wire(10, ROW, 12, ROW)
            .zones(3, 14, ROW);

    assertThat(weakSections(map)).containsExactly(section(3, 9, 12));
  }

  @Test
  void followsTheLineThroughAZone() {
    PowerMap map =
        plantOnTheLeft().wire(5, ROW, 6, ROW).zone(8, ROW).wire(10, ROW, 12, ROW).zones(3, 14, ROW);

    assertThat(weakSections(map)).containsExactly(section(4, 5, 6), section(3, 10, 12));
  }

  @Test
  void startsANewSectionWhereALineBranchesOff() {
    PowerMap map =
        plantOnTheLeft()
            .wire(5, ROW, 12, ROW)
            .zones(3, 14, ROW)
            .wire(8, ROW + 1, 8, ROW + 2)
            .zone(8, ROW + 4);

    assertThat(weakSections(map)).containsExactly(section(4, 5, 8), section(3, 9, 12));
  }
}
