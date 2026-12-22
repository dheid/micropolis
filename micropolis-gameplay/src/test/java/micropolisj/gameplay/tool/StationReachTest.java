package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A station with its center at 16,16 has the road north of it, row 14. */
class StationReachTest {

  private static final int ROW = 14;

  private final City city = TownFixture.flatCity(1);

  StationReachTest() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);
  }

  private void road(int fromX, int toX, int row) {
    for (int x = fromX; x <= toX; x++) {
      city.getCityMap().setTile(x, row, TileConstants.ROADS);
    }
  }

  private static List<CityLocation> tiles(int fromX, int toX) {
    return IntStream.rangeClosed(fromX, toX).mapToObj(x -> new CityLocation(x, ROW)).toList();
  }

  private Set<CityLocation> reach() {
    return new StationReach(city.getToolTarget()).roadsFrom(16, 16);
  }

  @Test
  void endsThirtyTwoRoadTilesFromTheStation() {
    road(17, 70, ROW);

    assertThat(reach()).containsExactlyElementsOf(tiles(17, 48));
  }

  @Test
  void doesNotCrossAGapOfOneBareTile() {
    road(17, 30, ROW);
    road(32, 70, ROW);

    assertThat(reach()).containsExactlyElementsOf(tiles(17, 30));
  }

  @Test
  void ignoresARoadThatDoesNotTouchTheStation() {
    road(17, 70, ROW - 1);

    assertThat(reach()).isEmpty();
  }

  @Test
  void findsNothingWithTheRuleOff() {
    road(17, 70, ROW);
    city.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ false);

    assertThat(reach()).isEmpty();
  }

  @Test
  void findsNothingInTheClassicMode() {
    road(17, 70, ROW);
    city.getSettings().setMode(GameMode.CLASSIC);
    city.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ true);

    assertThat(reach()).isEmpty();
  }
}
