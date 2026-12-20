package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import micropolisj.presentation.compose.map.CityMapState;
import org.junit.jupiter.api.Test;

class MiniMapsTest {
  @Test
  void showsTheCityThatIsPlayed() {
    City city = new City(new Random(1));
    CityMapState map = new CityMapState(city.getMapSource(), 16, new FakeScheduler());

    assertThat(MiniMaps.forMap(city.getMapSource(), map).getMiniMap().getCity())
        .isSameAs(city.getMapSource());
  }
}
