package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.overlay.RailNoise;
import micropolisj.gameplay.overlay.WideRoadFumes;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** The causes the query derives from the readings of the overlays at a built, powered zone. */
class ZoneCausesReadingsTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);

  /** The causes at a powered home whose overlays read as given. */
  private ZoneCauses causesWith(
      int pollution, int crime, int police, int landValue, int traffic, int growth) {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    city.getCityMap().setTilePower(X, Y, /* power= */ true);
    CityOverlays overlays =
        new CityOverlays(
            new FixedOverlay(pollution),
            new FixedOverlay(crime),
            new FixedOverlay(0),
            new FixedOverlay(growth),
            new FixedOverlay(0),
            new FixedOverlay(police),
            new FixedOverlay(landValue),
            new FixedOverlay(traffic),
            city.getMapSource().overlays().center());
    return new ZoneCauses(
        city.getCityMap(),
        overlays,
        new FixedDemand(500, 500, 500),
        new PollutionSources(
            city.getCityMap(),
            new RailNoise(new FixedOverlay(traffic), city.getSettings()),
            new WideRoadFumes(new FixedOverlay(traffic))),
        city.getSettings(),
        new TripCheck(city.getCityMap(), city.getSettings()));
  }

  @Test
  void blamesHeavyTraffic() {
    assertThat(causesWith(0, 0, 0, 200, 200, 1).causesAt(X, Y)).contains(ZoneCause.HEAVY_TRAFFIC);
  }

  @Test
  void ignoresLightTraffic() {
    assertThat(causesWith(0, 0, 0, 200, 100, 1).causesAt(X, Y))
        .doesNotContain(ZoneCause.HEAVY_TRAFFIC);
  }

  @Test
  void blamesTooFewPoliceWhereCrimeIsHigh() {
    assertThat(causesWith(0, 200, 20, 200, 0, 1).causesAt(X, Y)).contains(ZoneCause.FEW_POLICE);
  }

  @Test
  void doesNotBlamePoliceWhereTheyPatrol() {
    assertThat(causesWith(0, 200, 150, 200, 0, 1).causesAt(X, Y))
        .doesNotContain(ZoneCause.FEW_POLICE);
  }

  @Test
  void blamesTheLocationForCheapLand() {
    assertThat(causesWith(0, 0, 0, 40, 0, 1).causesAt(X, Y)).contains(ZoneCause.REMOTE_LOCATION);
  }

  @Test
  void blamesPollutionThatNoSourceNearbyExplains() {
    assertThat(causesWith(50, 0, 0, 200, 0, 1).causesAt(X, Y))
        .contains(ZoneCause.POLLUTION_DRIFTS_IN);
  }

  @Test
  void leavesTheLocationAloneWherePollutionIsTheReasonForCheapLand() {
    assertThat(causesWith(50, 0, 0, 40, 0, 1).causesAt(X, Y))
        .doesNotContain(ZoneCause.REMOTE_LOCATION);
  }

  @Test
  void namesNothingWhereAllIsWell() {
    assertThat(causesWith(0, 0, 150, 200, 0, 1).causesAt(X, Y)).isEmpty();
  }
}
