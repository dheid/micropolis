package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class ScanAllocationTest {

  private static final int RUNS = 200;

  private final CityParts parts = TownFixture.flatParts(7);

  private final City city = TownFixture.buildTown(new City(parts));

  /** The average bytes one run allocates after a warm-up. */
  private static long allocatedPerRun(Runnable scan) {
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      scan.run();
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      scan.run();
    }
    return (threads.getCurrentThreadAllocatedBytes() - before) / RUNS;
  }

  @Test
  void scanningThePopulationDensityAllocatesNothing() {
    PopulationDensityScan scan =
        new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings());

    assertThat(allocatedPerRun(scan::scan)).isLessThan(100);
  }

  @Test
  void scanningPollutionAndLandValueAllocatesNothing() {
    PollutionLandValueScan scan =
        new PollutionLandValueScan(
            parts.getMap(),
            new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            city.getRandom(),
            city.getSettings());
    OverlayView crime = city.getMapSource().overlays().crime();

    assertThat(allocatedPerRun(() -> scan.scan(crime, 0))).isLessThan(100);
  }

  @Test
  void scanningPollutionAndLandValueOfAModernCityAllocatesNothing() {
    city.getSettings().setMode(GameMode.MODERN);
    PopulationDensityScan population =
        new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings());
    population.getCityCenters().addHall(30, 30);
    PollutionLandValueScan scan =
        new PollutionLandValueScan(
            parts.getMap(),
            population,
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
            city.getRandom(),
            city.getSettings());
    OverlayView crime = city.getMapSource().overlays().crime();

    assertThat(allocatedPerRun(() -> scan.scan(crime, 0))).isLessThan(100);
  }

  @Test
  void scanningCrimeAllocatesNothing() {
    TownFixture.tick(city, 500);
    CrimeScan scan =
        new CrimeScan(
            city.getCityMap().getWidth(), city.getCityMap().getHeight(), city.getRandom());
    OverlayView landValue = city.getMapSource().overlays().pollution();

    assertThat(
            allocatedPerRun(() ->
                scan.scan(
                    landValue,
                    city.getMapSource().overlays().populationDensity(),
                    city.getMapSource().overlays().policeCoverage(),
                    0)))
        .isLessThan(100);
  }

  @Test
  void spreadingCoverageAllocatesNothing() {
    StationCoverage coverage = new StationCoverage(parts.getMap(), parts.getSettings());

    assertThat(allocatedPerRun(coverage::spread)).isLessThan(100);
  }

  @Test
  void searchingTheRoadsOfAStationAllocatesNothing() {
    int width = city.getCityMap().getWidth();
    int height = city.getCityMap().getHeight();
    RoadReach reach = new RoadReach(width, height);
    OverlayGrid target = new OverlayGrid(width, height, OverlayGrid.EIGHTH);

    assertThat(allocatedPerRun(() -> reach.spread(parts.getMap(), 30, 23, 1000, target)))
        .isLessThan(100);
  }

  @Test
  void updatingTrafficAndGrowthAllocatesNothing() {
    TrafficMap traffic =
        new TrafficMap(city.getCityMap().getWidth(), city.getCityMap().getHeight());
    GrowthRateMap growth =
        new GrowthRateMap(city.getCityMap().getWidth(), city.getCityMap().getHeight());

    assertThat(
            allocatedPerRun(() -> {
              traffic.addTrip(0, 0, city.getRandom());
              traffic.decay();
              growth.decay();
            }))
        .isLessThan(100);
  }

  @Test
  void scanningTheMapOfAModernCityAllocatesNothing() {
    city.getSettings().setMode(GameMode.MODERN);
    TownFixture.tick(city, 5000);
    MapScan scan = new MapScan(parts, ModernBuildings.behaviors(parts));

    assertThat(allocatedPerRun(() -> scan.scan(0, parts.getMap().getWidth()))).isLessThan(100);
  }
}
