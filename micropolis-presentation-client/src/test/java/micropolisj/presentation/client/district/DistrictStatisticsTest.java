package micropolisj.presentation.client.district;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.OverlayView;
import org.junit.jupiter.api.Test;

class DistrictStatisticsTest {

  private static final OverlayView NONE = FakeOverlay.constant(0);

  private final Districts cutByRiver =
      Districts.divide(new DistrictMap(20, 20).column(10, TileConstants.RIVER));

  private static CityOverlays overlays(
      OverlayView populationDensity,
      OverlayView landValue,
      OverlayView crime,
      OverlayView pollution) {
    return new CityOverlays(
        pollution,
        crime,
        populationDensity,
        NONE,
        NONE,
        NONE,
        landValue,
        NONE,
        new FixedCenter(0, 0));
  }

  private static CityOverlays crime(OverlayView crime) {
    return overlays(NONE, NONE, crime, NONE);
  }

  @Test
  void givesEachDistrictItsOwnAverage() {
    OverlayView crime = new FakeOverlay((xpos, ypos) -> xpos < 10 ? 10 : 50);

    assertThat(DistrictStatistics.averagesOf(cutByRiver, crime(crime)))
        .extracting(DistrictAverages::crime)
        .containsExactly(10, 50);
  }

  @Test
  void countsTheTilesOfDistrictZeroNowhere() {
    OverlayView crime = new FakeOverlay((xpos, ypos) -> xpos == 10 ? 10_000 : 10);

    assertThat(DistrictStatistics.averagesOf(cutByRiver, crime(crime)))
        .extracting(DistrictAverages::crime)
        .containsExactly(10, 10);
  }

  @Test
  void ordersTheListByDistrictNumber() {
    Districts three =
        Districts.divide(
            new DistrictMap(30, 10).column(9, TileConstants.RIVER).column(19, TileConstants.RIVER));

    assertThat(DistrictStatistics.averagesOf(three, crime(NONE)))
        .extracting(DistrictAverages::district)
        .containsExactly(1, 2, 3);
  }

  @Test
  void countsTheTilesOfEachDistrict() {
    assertThat(DistrictStatistics.averagesOf(cutByRiver, crime(NONE)))
        .extracting(DistrictAverages::tiles)
        .containsExactly(200, 180);
  }

  @Test
  void averagesEachOverlayOnItsOwn() {
    CityOverlays overlays =
        overlays(
            FakeOverlay.constant(1),
            FakeOverlay.constant(2),
            FakeOverlay.constant(3),
            FakeOverlay.constant(4));

    assertThat(DistrictStatistics.averagesOf(Districts.divide(new DistrictMap(8, 8)), overlays))
        .containsExactly(new DistrictAverages(1, 64, 1, 2, 3, 4));
  }

  @Test
  void roundsTheAverageDown() {
    // one tile of 64 is short of an average of 7
    OverlayView crime = new FakeOverlay((xpos, ypos) -> xpos == 0 && ypos == 0 ? 6 : 7);

    assertThat(DistrictStatistics.averagesOf(Districts.divide(new DistrictMap(8, 8)), crime(crime)))
        .extracting(DistrictAverages::crime)
        .containsExactly(6);
  }
}
