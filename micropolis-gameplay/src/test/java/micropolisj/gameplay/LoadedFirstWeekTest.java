package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** A loaded city goes on with the population it had, although it starts in the middle of a week. */
class LoadedFirstWeekTest {

  /** Long enough for the advisor to count the people of the first week. */
  private static final int FIRST_WEEK = 12 * 2;

  @Test
  void countsTheZonesOfALoadedCityOnce() throws IOException {
    City town = TownFixture.town(7);
    // saved in week 128, one of those in which the advisor counts, after the map scan
    TownFixture.tick(town, 4000 + 96 + 20);
    City loaded = new City(new Random(1));
    loaded.getStorage().open(new ByteArrayInputStream(town.getStorage().toBytes()));

    TownFixture.tick(loaded, FIRST_WEEK);

    assertThat(loaded.getPopulation().getAsInt())
        .isLessThan(town.getPopulation().getAsInt() * 3 / 2);
  }
}
