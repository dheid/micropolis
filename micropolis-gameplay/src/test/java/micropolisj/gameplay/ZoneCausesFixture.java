package micropolisj.gameplay;

import java.util.List;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.overlay.RailNoise;
import micropolisj.gameplay.overlay.WideRoadFumes;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.view.ZoneCause;

/** The causes of a clean, safe town whose population density and land value are fixed. */
final class ZoneCausesFixture {
  private ZoneCausesFixture() {}

  static List<ZoneCause> causesAt(
      City city, DemandView demand, int density, int landValue, int x, int y) {
    FixedOverlay none = new FixedOverlay(0);
    CityOverlays overlays =
        new CityOverlays(
            none,
            none,
            new FixedOverlay(density),
            none,
            none,
            none,
            new FixedOverlay(landValue),
            none,
            city.getMapSource().overlays().center());
    return new ZoneCauses(
            city.getCityMap(),
            overlays,
            demand,
            new PollutionSources(
                city.getCityMap(),
                new RailNoise(none, city.getSettings()),
                new WideRoadFumes(none)),
            city.getSettings(),
            new TripCheck(city.getCityMap(), city.getSettings()))
        .causesAt(x, y);
  }
}
