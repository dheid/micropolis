package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;

/** Some of the sample maps hold no zone, but numbers of inhabitants that are only rubbish. */
class LoadedEmptyMapTest {

  @Test
  void knowsThatAMapWithoutZonesHasNoInhabitants() throws IOException {
    CityParts parts = TownFixture.flatParts(7);
    parts.getHistory().getRes()[0] = 30_000;
    City loaded = TownFixture.flatCity(7);

    loaded.getStorage().open(new ByteArrayInputStream(new City(parts).getStorage().toBytes()));

    assertThat(loaded.getPopulation().getAsInt()).isZero();
  }
}
