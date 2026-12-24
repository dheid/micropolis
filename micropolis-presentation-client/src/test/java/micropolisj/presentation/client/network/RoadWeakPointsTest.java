package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The roads on which several zones depend alone, with a grid of roads in the west. */
class RoadWeakPointsTest {
  /** A grid of roads and an island with a ring road and 4 zones, one bridge between them. */
  private static PowerMap gridAndIsland() {
    PowerMap map = new PowerMap(40, 20);
    for (int line = 2; line <= 10; line += 4) {
      map.lay(ROADS, 2, line, 10, line).lay(ROADS, line, 2, line, 10);
    }
    return map.lay(HBRIDGE, 11, 6, 19, 6)
        .lay(ROADS, 20, 6, 31, 6)
        .lay(ROADS, 20, 8, 31, 8)
        .lay(ROADS, 20, 7, 20, 7)
        .lay(ROADS, 31, 7, 31, 7)
        .zones(4, 21, 4);
  }

  private static PowerMap withRailBridge() {
    return gridAndIsland().lay(LHRAIL, 11, 8, 19, 8);
  }

  private static List<WeakSection> weakSections(PowerMap map, boolean railsCountAsRoads) {
    return NetworkWeakPoints.ofRoads(railsCountAsRoads).find(map);
  }

  private static WeakSection theOnlyBridge() {
    return new WeakSection(
        4, IntStream.rangeClosed(10, 20).mapToObj(x -> new CityLocation(x, 6)).toList());
  }

  @Test
  void reportsEveryTileOfTheOnlyBridgeToFourZones() {
    assertThat(weakSections(gridAndIsland(), /* railsCountAsRoads= */ false))
        .containsExactly(theOnlyBridge());
  }

  @Test
  void reportsNothingWithASecondBridge() {
    PowerMap map = gridAndIsland().lay(HBRIDGE, 11, 8, 19, 8);

    assertThat(weakSections(map, /* railsCountAsRoads= */ false)).isEmpty();
  }

  @Test
  void takesNoRailForARoadWithoutTheRule() {
    assertThat(weakSections(withRailBridge(), /* railsCountAsRoads= */ false))
        .containsExactly(theOnlyBridge());
  }

  @Test
  void takesARailForARoadWithTheRule() {
    assertThat(weakSections(withRailBridge(), /* railsCountAsRoads= */ true)).isEmpty();
  }
}
