package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class DistrictCentersTest {

  private static final char COMMERCIAL_ZONE_CENTER = 436;

  /** A cell of 8 x 8 tiles away from the edges of the map. */
  private static final int LEFT = 40;

  private static final int TOP = 40;

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final DistrictCenters districts = new DistrictCenters(map.getWidth(), map.getHeight());

  /** Zone centers side by side in the cell, which is all the counting looks at. */
  private void zonesInTheCell(int count) {
    for (int i = 0; i < count; i++) {
      map.setTile(LEFT + i % 8, TOP + i / 8, COMMERCIAL_ZONE_CENTER);
    }
  }

  private int distanceOfTheCell() {
    districts.find(map);
    return districts.distanceAt(LEFT, TOP);
  }

  @Test
  void anEmptyMapHasNoDistrictAnywhere() {
    districts.find(map);

    assertThat(
            IntStream.range(0, map.getWidth())
                .flatMap(
                    x -> IntStream.range(0, map.getHeight()).map(y -> districts.distanceAt(x, y))))
        .containsOnly(32);
  }

  @Test
  void aSmoothedCountOfTwoGivesADistanceOf22() {
    zonesInTheCell(4);

    assertThat(distanceOfTheCell()).isEqualTo(22);
  }

  @Test
  void aSmoothedCountOfFourGivesTheShortestDistance() {
    zonesInTheCell(8);

    assertThat(distanceOfTheCell()).isEqualTo(12);
  }

  @Test
  void moreZonesGiveNoShorterDistance() {
    zonesInTheCell(20);

    assertThat(distanceOfTheCell()).isEqualTo(12);
  }

  @Test
  void theZonesOfAnEarlierSearchAreForgotten() {
    zonesInTheCell(8);
    districts.find(map);
    for (int i = 0; i < 8; i++) {
      map.setTile(LEFT + i, TOP, (char) 0);
    }

    assertThat(distanceOfTheCell()).isEqualTo(32);
  }
}
