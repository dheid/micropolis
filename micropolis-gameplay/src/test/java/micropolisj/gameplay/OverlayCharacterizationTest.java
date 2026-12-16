package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Pins every overlay of a simulated town, so that the scans can be restructured safely. */
class OverlayCharacterizationTest {

  private static int hash(OverlayView map) {
    int[][] cells = new int[map.getRows()][map.getColumns()];
    for (int row = 0; row < map.getRows(); row++) {
      for (int column = 0; column < map.getColumns(); column++) {
        cells[row][column] = map.cellAt(column, row);
      }
    }
    return Arrays.deepHashCode(cells);
  }

  private static int commercialRates(CityParts parts) {
    int[][] cells =
        new int[(parts.getMap().getHeight() + 7) / 8][(parts.getMap().getWidth() + 7) / 8];
    for (int row = 0; row < cells.length; row++) {
      for (int column = 0; column < cells[row].length; column++) {
        cells[row][column] = parts.getScans().getCommercialRate(column * 8, row * 8);
      }
    }
    return Arrays.deepHashCode(cells);
  }

  @Test
  void overlaysOfATownAreUnchanged() {
    CityParts parts = TownFixture.flatParts(7);
    City city = TownFixture.buildTown(new City(parts));
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 30);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 40, 30);
    TownFixture.tick(city, 5_000);
    city.getDisasters().fire();
    TownFixture.tick(city, 3_000);

    int[] land = new int[city.getCityMap().getWidth() * city.getCityMap().getHeight()];
    int[] traffic = new int[land.length];
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        land[y * city.getCityMap().getWidth() + x] =
            city.getMapSource().overlays().landValue().valueAt(x, y);
        traffic[y * city.getCityMap().getWidth() + x] =
            city.getMapSource().overlays().trafficDensity().valueAt(x, y);
      }
    }

    assertThat(
            Arrays.asList(
                hash(city.getMapSource().overlays().pollution()),
                hash(city.getMapSource().overlays().crime()),
                hash(city.getMapSource().overlays().populationDensity()),
                hash(city.getMapSource().overlays().growthRate()),
                hash(city.getMapSource().overlays().fireCoverage()),
                hash(city.getMapSource().overlays().policeCoverage()),
                commercialRates(parts),
                Arrays.hashCode(land),
                Arrays.hashCode(traffic),
                city.getMapSource().overlays().center().getCenterX(),
                city.getMapSource().overlays().center().getCenterY(),
                parts.getScans().getCrimeAverage(),
                parts.getScans().getPollutionAverage(),
                parts.getScans().getLandValueAverage(),
                parts.getScans().getTrafficAverage()))
        .containsExactly(
            753_164_370,
            806_372_908,
            -490_429_827,
            -2_145_125_241,
            1_673_020_224,
            1_208_294_336,
            1_985_674_228,
            1_912_029_441,
            -528_861_183,
            38,
            24,
            62,
            39,
            72,
            3);
  }
}
