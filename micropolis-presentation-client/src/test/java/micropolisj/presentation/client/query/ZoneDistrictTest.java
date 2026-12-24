package micropolisj.presentation.client.query;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.MapSource;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.district.DistrictMap;
import micropolisj.presentation.client.district.FakeOverlay;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The averages of the district on the card of a query: a river cuts the map in two. */
class ZoneDistrictTest {
  private static final int RIVER_COLUMN = 10;

  @BeforeAll
  static void english() {
    Locale.setDefault(Locale.ENGLISH);
  }

  // only the district east of the river has something to rate
  private static OverlayView east(int value) {
    return new FakeOverlay((xpos, ypos) -> xpos > RIVER_COLUMN ? value : 0);
  }

  private static MapSource cutByRiver() {
    MapSource any = new City(new Random(1)).getMapSource();
    CityOverlays unused = any.overlays();
    CityOverlays overlays =
        new CityOverlays(
            east(200),
            east(200),
            east(70),
            unused.growthRate(),
            unused.fireCoverage(),
            unused.policeCoverage(),
            east(100),
            unused.trafficDensity(),
            unused.center());
    return new MapSource(
        new DistrictMap(20, 20).column(RIVER_COLUMN, TileConstants.RIVER),
        overlays,
        any.sprites(),
        any.events(),
        any.wind());
  }

  private static ZoneDistrict districtOf(int x, GameMode mode) {
    return ZoneDistrict.atTile(cutByRiver(), mode, x, 3);
  }

  @Test
  void namesTheDistrictOfTheTile() {
    assertThat(districtOf(15, GameMode.MODERN).heading()).isEqualTo("District 2");
  }

  @Test
  void ratesTheAveragesOfTheDistrictAsTheQueryRatesATile() {
    assertThat(districtOf(15, GameMode.MODERN).levels())
        .containsExactly(
            new ZoneLevel(ZoneMeasure.DENSITY, "Density", "Medium", 2),
            new ZoneLevel(ZoneMeasure.VALUE, "Value", "Middle Class", 3),
            new ZoneLevel(ZoneMeasure.CRIME, "Crime", "Dangerous", 4),
            new ZoneLevel(ZoneMeasure.POLLUTION, "Pollution", "Very Heavy", 4));
  }

  @Test
  void givesAWaterTileNone() {
    assertThat(districtOf(RIVER_COLUMN, GameMode.MODERN)).isEqualTo(ZoneDistrict.NONE);
  }

  @Test
  void givesTheClassicModeNone() {
    assertThat(districtOf(15, GameMode.CLASSIC)).isEqualTo(ZoneDistrict.NONE);
  }

  @Test
  void knowsItsAverageOfAMeasure() {
    assertThat(districtOf(15, GameMode.MODERN).levelOf(ZoneMeasure.CRIME))
        .contains(new ZoneLevel(ZoneMeasure.CRIME, "Crime", "Dangerous", 4));
  }

  @Test
  void hasNoAverageOfTheGrowth() {
    assertThat(districtOf(15, GameMode.MODERN).levelOf(ZoneMeasure.GROWTH)).isEmpty();
  }
}
