package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Random;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.replay.RunFoundings;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeeklyMapTest {

  /*
   * These values are the maps that players get. A change of the map generator, of the seeds or of
   * the choice of the map changes the maps of all players, and their results of a week can no
   * longer be compared, so it is a deliberate decision and not an update of this test.
   */
  @ParameterizedTest
  @CsvSource({
    "2026-12-25,2026-W52,2647878541556834039,1,d4686996ed4a56d0",
    "2026-12-31,2026-W53,-5303141431044398222,2,c7f194e4ac3fdd28",
    "2027-01-04,2027-W01,8738431135098093218,1,f7cd5d57203b7532"
  })
  void staysTheSameMap(LocalDate day, String week, long seed, int level, String mapHash) {
    WeeklyMap map = WeeklyMap.onDay(day);

    assertThat(map.week() + " " + map.seed() + " " + map.level() + " " + hashOfMap(map.seed()))
        .isEqualTo(week + " " + seed + " " + level + " " + mapHash);
  }

  // in the zone of each clock it is already, or still, another week
  @ParameterizedTest
  @CsvSource({"2027-01-03T23:30:00Z,5,2026-W53", "2027-01-04T00:30:00Z,-5,2027-W01"})
  void takesTheWeekInUtcWhateverTheZoneOfTheClock(Instant now, int hours, String week) {
    Clock clock = Clock.fixed(now, ZoneOffset.ofHours(hours));

    assertThat(WeeklyMap.current(clock).week()).isEqualTo(week);
  }

  private static String hashOfMap(long seed) {
    City city = new City(new Random(0));
    RunFoundings.generateMap(city, seed);
    TileView tiles = city.getCityMap();
    Hasher hasher = Hashing.sha256().newHasher();
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        hasher.putChar(tiles.getTile(x, y));
      }
    }
    return hasher.hash().toString().substring(0, 16);
  }
}
