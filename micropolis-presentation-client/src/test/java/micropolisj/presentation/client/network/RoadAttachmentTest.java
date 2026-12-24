package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** Which roads zones hang on, and which part of the roads counts as the main one. */
class RoadAttachmentTest {
  private static PowerMap ring(int top) {
    return new PowerMap(40, 40)
        .lay(ROADS, 2, top, 10, top)
        .lay(ROADS, 2, top + 8, 10, top + 8)
        .lay(ROADS, 2, top, 2, top + 8)
        .lay(ROADS, 10, top, 10, top + 8);
  }

  private static PowerMap withTail(PowerMap map, int row) {
    return map.lay(ROADS, 11, row, 22, row).zones(3, 16, row - 2);
  }

  private static List<WeakSection> weakSections(PowerMap map) {
    return NetworkWeakPoints.ofRoads(/* railsCountAsRoads= */ false).find(map);
  }

  /** A section of 3 zones along the row of the tail, from the ring to the first zone. */
  private static WeakSection tail(int row) {
    return section(3, 10, row, 11, row, 12, row, 13, row, 14, row, 15, row);
  }

  private static WeakSection section(int zones, int... places) {
    int[][] pairs = new int[places.length / 2][];
    Arrays.setAll(pairs, i -> new int[] {places[2 * i], places[2 * i + 1]});
    return new WeakSection(
        zones, Arrays.stream(pairs).map(pair -> new CityLocation(pair[0], pair[1])).toList());
  }

  @Test
  void reportsTheBranchThatLeavesARing() {
    assertThat(weakSections(withTail(ring(2), 6))).containsExactly(tail(6));
  }

  @Test
  void keepsAZoneThatHasRoadsOnBothSidesOfTheTile() {
    PowerMap map = withTail(ring(2), 6).zone(12, 4);

    assertThat(weakSections(map)).containsExactly(tail(6));
  }

  @Test
  void reportsOnlyTheWayToTheZonesOfRoadsWithoutALoop() {
    PowerMap map =
        new PowerMap(40, 20)
            .lay(ROADS, 1, 10, 30, 10)
            .lay(ROADS, 15, 3, 15, 9)
            .zone(13, 4)
            .zone(17, 4)
            .zone(13, 7);

    assertThat(weakSections(map)).containsExactly(section(3, 15, 10, 15, 9, 15, 8));
  }

  @Test
  void takesTheFirstOfTwoEquallyLargePartsAsTheMainOne() {
    PowerMap map = withTail(ring(2), 6);
    PowerMap twice =
        withTail(map.lay(ROADS, 2, 20, 10, 20).lay(ROADS, 2, 28, 10, 28), 24)
            .lay(ROADS, 2, 20, 2, 28)
            .lay(ROADS, 10, 20, 10, 28);

    assertThat(weakSections(twice)).containsExactly(tail(6));
  }

  @Test
  void attachesALargeBuildingByTheRoadsAlongItsSides() {
    PowerMap map = ring(2).lay(ROADS, 11, 6, 20, 6).plant(14, 8).plant(18, 8).plant(14, 3);

    assertThat(weakSections(map)).containsExactly(section(3, 10, 6, 11, 6, 12, 6, 13, 6));
  }
}
