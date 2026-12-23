package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.ZoneType;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.presentation.client.tutorial.ZonePlaces;

/**
 * What the tests of the lessons read in a city, measured apart from the conditions of the steps.
 */
final class CityNumbers {

  private CityNumbers() {}

  static List<CityLocation> homes(City city) {
    return ZonePlaces.centersOf(city.getCityMap(), ZoneType.RESIDENTIAL);
  }

  static int yearlyBalance(City city) {
    BudgetNumbers year = city.getBudgetNumbers().get();
    return year.getTaxIncome()
        - year.getRoadFunded()
        - year.getFireFunded()
        - year.getPoliceFunded();
  }

  static double atHomes(City city, OverlayView map) {
    return homes(city).stream()
        .mapToInt(home -> map.valueAt(home.getX(), home.getY()))
        .average()
        .orElse(0);
  }

  static long homesWithFireCover(City city) {
    OverlayView cover = city.getMapSource().overlays().fireCoverage();
    return homes(city).stream()
        .filter(home -> cover.valueAt(home.getX(), home.getY()) > 100)
        .count();
  }

  /** The mean traffic on the roads between the homes in the west and the industry in the east. */
  static double trafficBetween(City city) {
    OverlayView traffic = city.getMapSource().overlays().trafficDensity();
    int roads = 0;
    int sum = 0;
    for (int y = 40; y <= 60; y++) {
      for (int x = 52; x <= 59; x++) {
        if (TileConstants.isRoadAny(city.getCityMap().getTile(x, y))) {
          roads++;
          sum += traffic.valueAt(x, y);
        }
      }
    }
    return roads == 0 ? 0 : (double) sum / roads;
  }

  static List<CityProblem> problems(City city) {
    return List.of(city.getEvaluation().getProblemOrder());
  }
}
