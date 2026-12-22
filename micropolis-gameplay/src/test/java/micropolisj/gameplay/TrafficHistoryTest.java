package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.checkpoint.CityCheckpoint;
import org.junit.jupiter.api.Test;

/** The traffic average of the city in its history, which a graph shows (#1280). */
class TrafficHistoryTest {

  private static final int LONG_TERM_START = 120;

  /** The rows of the town, where land value gives the traffic a place in the average. */
  private static final int FIRST_ROW = 15;

  private static final int SOME_ROWS = 6;
  private static final int TRIPS_TO_FILL_THE_MAP = 100;

  private final CityParts parts = TownFixture.townParts(3);
  private final City city = new City(parts);

  TrafficHistoryTest() {
    TownFixture.tick(city, 700);
    addTrips(SOME_ROWS, 1);
  }

  private void addTrips(int rows, int perTile) {
    for (int y = FIRST_ROW; y < FIRST_ROW + rows; y++) {
      for (int x = 0; x < parts.getMap().getWidth(); x++) {
        for (int i = 0; i < perTile; i++) {
          parts.getScans().getTraffic().addTrip(x, y, parts.getRandom());
        }
      }
    }
  }

  @Test
  void recordsTheAverageOfTheCensus() {
    int average = parts.getScans().measureTrafficAverage();

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getHistory().getTraffic()[0]).isPositive().isEqualTo(average);
  }

  @Test
  void movesTheEarlierEntryBack() {
    parts.getRecorder().recordShortTerm();
    int first = parts.getHistory().getTraffic()[0];
    addTrips(SOME_ROWS, 2);

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getHistory().getTraffic()[1]).isPositive().isEqualTo(first);
  }

  @Test
  void keepsTheLatestShortTermValueInTheYearlyRecord() {
    parts.getRecorder().recordShortTerm();

    parts.getRecorder().recordLongTerm();

    assertThat(parts.getHistory().getTraffic()[LONG_TERM_START])
        .isPositive()
        .isEqualTo(parts.getHistory().getTraffic()[0]);
  }

  @Test
  void recordsAnAverageAboveTheByteAs255() {
    addTrips(parts.getMap().getHeight() - FIRST_ROW, TRIPS_TO_FILL_THE_MAP);

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getHistory().getTraffic()[0]).isEqualTo(255);
  }

  @Test
  void leavesTheAverageOfTheEvaluationAlone() {
    int evaluated = parts.getScans().getTrafficAverage();
    addTrips(parts.getMap().getHeight() - FIRST_ROW, TRIPS_TO_FILL_THE_MAP);

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getScans().getTrafficAverage()).isEqualTo(evaluated);
  }

  @Test
  void aCheckpointRestoresTheSeries() {
    parts.getRecorder().recordShortTerm();
    int recorded = parts.getHistory().getTraffic()[0];
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    addTrips(parts.getMap().getHeight() - FIRST_ROW, TRIPS_TO_FILL_THE_MAP);
    parts.getRecorder().recordShortTerm();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getHistory().getTraffic()[0]).isPositive().isEqualTo(recorded);
  }
}
