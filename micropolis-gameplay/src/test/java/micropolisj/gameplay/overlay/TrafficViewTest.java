package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** What the traffic map shows where trains and cars pass through the same section. */
class TrafficViewTest {

  private static final int X = 4;
  private static final int Y = 4;
  private static final int CARS = 50;
  private static final int TRAINS = 200;

  private final CityMap map = TownFixture.flatParts(1).getMap();
  private final TrafficMap traffic = new TrafficMap(map.getWidth(), map.getHeight());
  private final TrafficView view = new TrafficView(map, traffic.getDensity(), traffic.getRails());

  TrafficViewTest() {
    traffic.getDensity().setValue(X, Y, CARS);
    traffic.getRails().setValue(X, Y, TRAINS);
  }

  private int trafficOf(char tile) {
    map.setTile(X, Y, tile);
    return view.valueAt(X, Y);
  }

  @Test
  void aRoadShowsItsCarsOnly() {
    assertThat(trafficOf(ROADS)).isEqualTo(CARS);
  }

  @Test
  void aRailShowsTheBusierOfBoth() {
    assertThat(trafficOf(LHRAIL)).isEqualTo(TRAINS);
  }

  @Test
  void aCrossingShowsTheBusierOfBoth() {
    assertThat(trafficOf(HRAILROAD)).isEqualTo(TRAINS);
  }

  @Test
  void aSectionShowsTheBusierOfBoth() {
    assertThat(view.cellAt(X / view.getCellSize(), Y / view.getCellSize())).isEqualTo(TRAINS);
  }
}
