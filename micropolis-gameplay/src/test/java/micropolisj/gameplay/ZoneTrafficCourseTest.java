package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.TrafficCourse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What the query tool finds of the course of the traffic on a road (#1273). */
class ZoneTrafficCourseTest {
  private static final int X = 30;
  private static final int Y = 30;
  private static final int YEAR_OF_CYCLES = 100;
  private static final int SHORT_WHILE = 8;
  private static final int TRIPS_OF_A_BUSY_ROAD = 4;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @BeforeEach
  void modernRoad() {
    city.getSettings().setMode(GameMode.MODERN);
    parts.getMap().setTile(X, Y, TileConstants.ROADS);
  }

  private void cycles(int count, int trips) {
    for (int i = 0; i < count; i++) {
      for (int trip = 0; trip < trips; trip++) {
        parts.getScans().getTraffic().addTrip(X, Y, parts.getRandom());
      }
      parts.getScans().decayTraffic();
    }
  }

  private TrafficCourse courseOfTheRoad() {
    return city.getZoneQuery().statusAt(X, Y).getTrafficCourse();
  }

  @Test
  void aRoadOfANewCityIsSteady() {
    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void aBusyRoadIsSteady() {
    cycles(YEAR_OF_CYCLES, TRIPS_OF_A_BUSY_ROAD);

    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.STEADY);
  }

  @Test
  void aRoadThatTheTrafficLeavesIsEasing() {
    cycles(YEAR_OF_CYCLES, TRIPS_OF_A_BUSY_ROAD);
    cycles(SHORT_WHILE, 0);

    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.EASING);
  }

  @Test
  void aRoadThatTheTrafficFindsIsRising() {
    cycles(YEAR_OF_CYCLES, 0);
    cycles(SHORT_WHILE, TRIPS_OF_A_BUSY_ROAD);

    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.RISING);
  }

  @Test
  void aRestoredCheckpointKeepsTheCourse() {
    cycles(YEAR_OF_CYCLES, TRIPS_OF_A_BUSY_ROAD);
    cycles(SHORT_WHILE, 0);
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    cycles(YEAR_OF_CYCLES, 0);
    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.EASING);
  }

  @Test
  void theClassicModeFindsNoCourse() {
    cycles(YEAR_OF_CYCLES, TRIPS_OF_A_BUSY_ROAD);
    cycles(SHORT_WHILE, 0);
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(courseOfTheRoad()).isEqualTo(TrafficCourse.STEADY);
  }
}
