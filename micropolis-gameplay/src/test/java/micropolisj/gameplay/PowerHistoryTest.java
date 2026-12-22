package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.checkpoint.CityCheckpoint;
import org.junit.jupiter.api.Test;

/** The share of the power capacity in use in the history of the city (#1288). */
class PowerHistoryTest {

  private static final int LONG_TERM_START = 120;

  /** A line of 60 tiles with its plant on a capacity of 100 tiles. */
  private static final int TILES = 60;

  private static final int CAPACITY = 100;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private void distribute(int tiles) {
    for (int x = 1; x < tiles; x++) {
      parts.getMap().setTile(10 + x, 10, LHPOWER);
    }
    parts.getMap().setTile(10, 10, POWERPLANT);
    parts.getPowerGrid().addPlant(10, 10);
    parts.getPowerGrid().distribute(CAPACITY);
  }

  @Test
  void recordsTheUseOfTheCensus() {
    distribute(TILES);

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getHistory().getPower()[0]).isEqualTo(60);
  }

  @Test
  void movesTheEarlierEntryBack() {
    distribute(TILES);
    parts.getRecorder().recordShortTerm();

    parts.getRecorder().recordShortTerm();

    assertThat(parts.getHistory().getPower()[1]).isEqualTo(60);
  }

  @Test
  void keepsTheLatestShortTermValueInTheYearlyRecord() {
    distribute(TILES);
    parts.getRecorder().recordShortTerm();

    parts.getRecorder().recordLongTerm();

    assertThat(parts.getHistory().getPower()[LONG_TERM_START]).isEqualTo(60);
  }

  @Test
  void aCheckpointRestoresTheSeries() {
    distribute(TILES);
    parts.getRecorder().recordShortTerm();
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    parts.getPowerGrid().distribute(0);
    parts.getRecorder().recordShortTerm();

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(parts.getHistory().getPower()[0]).isEqualTo(60);
  }
}
