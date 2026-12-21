package micropolisj.presentation.client.maplook;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

class RouteLineTest {

  private static List<CityLocation> row(int length) {
    List<CityLocation> tiles = new ArrayList<>();
    for (int step = 0; step < length; step++) {
      tiles.add(new CityLocation(10 + step, 4));
    }
    return tiles;
  }

  private static List<CityLocation> lShape() {
    List<CityLocation> tiles = row(5);
    for (int step = 1; step <= 4; step++) {
      tiles.add(new CityLocation(14, 4 + step));
    }
    return tiles;
  }

  @Test
  void aRowOfTilesIsOneSegment() {
    assertThat(RouteLine.through(row(8)).corners())
        .containsExactly(new CityLocation(10, 4), new CityLocation(17, 4));
  }

  @Test
  void anLShapeHasTheCornerBetween() {
    assertThat(RouteLine.through(lShape()).corners())
        .containsExactly(new CityLocation(10, 4), new CityLocation(14, 4), new CityLocation(14, 8));
  }

  @Test
  void anEmptyRouteHasNoPoints() {
    assertThat(RouteLine.through(List.of()).corners()).isEmpty();
  }

  @Test
  void theArrowPointsAlongTheLastSegment() {
    RouteLine line = RouteLine.through(lShape());

    assertThat(new int[] {line.arrowDx(), line.arrowDy()}).containsExactly(0, 1);
  }

  @Test
  void theArrowOfARowPointsWest() {
    List<CityLocation> west = new ArrayList<>(row(4));
    Collections.reverse(west);

    assertThat(RouteLine.through(west).arrowDx()).isEqualTo(-1);
  }

  @Test
  void aSingleTileHasNoDirection() {
    assertThat(RouteLine.through(row(1)).hasArrow()).isFalse();
  }
}
