package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FIRE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MicropolisTest {

  private final Micropolis micropolis = new Micropolis(new Random(1));

  @Test
  void aNewCityIsAnEmptyMapOfTheStandardSize() {
    assertThat(micropolis)
        .extracting(
            town -> town.getCityMap().getWidth(),
            town -> town.getCityMap().getHeight(),
            city -> city.getCityMap().getTile(0, 0))
        .containsExactly(120, 100, DIRT);
  }

  @Test
  void returnsTheTileThatWasSet() {
    micropolis.getCityMap().setTile(5, 5, FIRE);

    assertThat(micropolis.getCityMap().getTile(5, 5)).isEqualTo(FIRE);
  }

  @ParameterizedTest
  @CsvSource({"0, 0, true", "119, 99, true", "-1, 0, false", "120, 0, false", "0, 100, false"})
  void knowsWhichPositionsAreOnTheMap(int x, int y, boolean onTheMap) {
    assertThat(micropolis.getCityMap().testBounds(x, y)).isEqualTo(onTheMap);
  }

  @Test
  void emptyCityDemandsResidentsAndIndustryButNoCommerce() {
    // an empty city has no jobs: residents and industry demand growth,
    // while commerce (which needs customers) does not
    for (int i = 0; i < 64; i++) {
      micropolis.getSimulation().step().animate();
    }

    assertThat(micropolis.getDemand())
        .extracting(DemandView::getResValve, DemandView::getComValve, DemandView::getIndValve)
        .containsExactly(180, -600, 600);
  }

  @Test
  void canStartAFireInAnEmptyCity() {
    assertThatNoException().isThrownBy(micropolis.getDisasters()::fire);
  }

  @Test
  void canStartAnEarthquakeInAnEmptyCity() {
    assertThatNoException().isThrownBy(micropolis.getDisasters()::earthquake);
  }

  @Test
  void canAnimateAnEmptyCity() {
    assertThatNoException().isThrownBy(micropolis.getSimulation().step()::animate);
  }
}
