package micropolisj.presentation.playtest.check;

import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.PWRBIT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.playtest.BrokenCities;
import org.junit.jupiter.api.Test;

class MapChecksTest {

  /** The first tile of the animation of a smoking industrial zone and its zone center. */
  private static final char SMOKE = 852;

  private static final char SMOKING_ZONE = 625;

  private final City city = BrokenCities.empty();

  @Test
  void findsNothingInAnEmptyCity() {
    assertThat(MapChecks.inspect(city.getCityMap())).isEmpty();
  }

  @Test
  void findsNothingInNewBuildings() {
    MicropolisTool.POWERPLANT.beginStroke(city.getToolTarget(), 10, 10).apply();
    MicropolisTool.AIRPORT.beginStroke(city.getToolTarget(), 30, 30).apply();

    assertThat(MapChecks.inspect(city.getCityMap())).isEmpty();
  }

  @Test
  void findsATileThatDoesNotExist() {
    city.getCityMap().setTile(3, 4, LOMASK);

    assertThat(MapChecks.inspect(city.getCityMap()))
        .extracting(Observation::check, Observation::kind, Observation::x, Observation::y)
        .containsExactly(tuple(Check.TILE_VALUES, "UNKNOWN_TILE", 3, 4));
  }

  @Test
  void doesNotTakeAModernNumberWithoutTileForTheOneInItsLowBits() {
    city.getCityMap().setTile(3, 4, (char) 32_000);

    assertThat(MapChecks.inspect(city.getCityMap()))
        .extracting(Observation::detail)
        .containsExactly("tile 32000");
  }

  @Test
  void findsABuildingThatSticksOutOfTheMap() {
    city.getCityMap().setTile(0, 5, (char) 244);

    assertThat(MapChecks.inspect(city.getCityMap()))
        .extracting(Observation::kind)
        .containsExactly("OUT_OF_MAP");
  }

  @Test
  void findsBuildingsThatOverlap() {
    city.getCityMap().setTile(5, 5, (char) 244);
    city.getCityMap().setTile(6, 5, (char) 244);

    assertThat(MapChecks.inspect(city.getCityMap()))
        .extracting(Observation::kind)
        .contains("OVERLAPPING");
  }

  @Test
  void findsAnAnimationOfPowerWithoutPower() {
    city.getCityMap().setTile(5, 5, SMOKING_ZONE);
    city.getCityMap().setTile(4, 4, SMOKE);

    assertThat(MapChecks.inspect(city.getCityMap()))
        .extracting(Observation::check, Observation::x, Observation::y)
        .containsExactly(tuple(Check.POWER, 4, 4));
  }

  @Test
  void acceptsAnAnimationOfPowerWithPower() {
    city.getCityMap().setTile(5, 5, SMOKING_ZONE);
    city.getCityMap().setTilePower(5, 5, /* power= */ true);
    city.getCityMap().setTile(4, 4, (char) (SMOKE & ~PWRBIT));

    assertThat(MapChecks.inspect(city.getCityMap())).isEmpty();
  }
}
