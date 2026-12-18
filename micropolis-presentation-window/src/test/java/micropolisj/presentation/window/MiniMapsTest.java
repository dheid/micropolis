package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import javax.swing.JScrollPane;
import micropolisj.gameplay.City;
import micropolisj.testing.CityMaps;
import org.junit.jupiter.api.Test;

class MiniMapsTest {
  @Test
  void showsTheCityThatIsPlayed() {
    City city = new City(new Random(1));

    assertThat(
            MiniMaps.forMap(city.getMapSource(), CityMaps.drawingArea(city), new JScrollPane())
                .getCity())
        .isSameAs(city.getMapSource());
  }
}
