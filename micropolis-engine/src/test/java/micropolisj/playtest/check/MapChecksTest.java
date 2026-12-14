package micropolisj.playtest.check;

import static micropolisj.engine.map.TileConstants.LOMASK;
import static micropolisj.engine.map.TileConstants.PWRBIT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import micropolisj.engine.Micropolis;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.playtest.BrokenCities;
import org.junit.jupiter.api.Test;

class MapChecksTest {

  /** The first tile of the animation of a smoking industrial zone and its zone center. */
  private static final char SMOKE = 852;

  private static final char SMOKING_ZONE = 625;

  private final Micropolis city = BrokenCities.empty();

  @Test
  void findsNothingInAnEmptyCity() {
    assertThat(MapChecks.inspect(city)).isEmpty();
  }

  @Test
  void findsNothingInNewBuildings() {
    MicropolisTool.POWERPLANT.beginStroke(city, 10, 10).apply();
    MicropolisTool.AIRPORT.beginStroke(city, 30, 30).apply();

    assertThat(MapChecks.inspect(city)).isEmpty();
  }

  @Test
  void findsATileThatDoesNotExist() {
    city.setTile(3, 4, LOMASK);

    assertThat(MapChecks.inspect(city))
        .extracting(Observation::check, Observation::kind, Observation::x, Observation::y)
        .containsExactly(tuple(Check.TILE_VALUES, "UNKNOWN_TILE", 3, 4));
  }

  @Test
  void findsABuildingThatSticksOutOfTheMap() {
    city.setTile(0, 5, (char) 244);

    assertThat(MapChecks.inspect(city)).extracting(Observation::kind).containsExactly("OUT_OF_MAP");
  }

  @Test
  void findsBuildingsThatOverlap() {
    city.setTile(5, 5, (char) 244);
    city.setTile(6, 5, (char) 244);

    assertThat(MapChecks.inspect(city)).extracting(Observation::kind).contains("OVERLAPPING");
  }

  @Test
  void findsAnAnimationOfPowerWithoutPower() {
    city.setTile(5, 5, SMOKING_ZONE);
    city.setTile(4, 4, SMOKE);

    assertThat(MapChecks.inspect(city))
        .extracting(Observation::check, Observation::x, Observation::y)
        .containsExactly(tuple(Check.POWER, 4, 4));
  }

  @Test
  void acceptsAnAnimationOfPowerWithPower() {
    city.setTile(5, 5, SMOKING_ZONE);
    city.setTilePower(5, 5, /* power= */ true);
    city.setTile(4, 4, (char) (SMOKE & ~PWRBIT));

    assertThat(MapChecks.inspect(city)).isEmpty();
  }
}
