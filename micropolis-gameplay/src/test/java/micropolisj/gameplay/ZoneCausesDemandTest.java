package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.gameplay.overlay.PollutionSources;
import micropolisj.gameplay.overlay.RailNoise;
import micropolisj.gameplay.overlay.WideRoadFumes;
import micropolisj.gameplay.route.TripCheck;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** A zone that does not grow is explained by the demand of its kind. */
class ZoneCausesDemandTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final City city = TownFixture.flatCity(1);

  /** The causes at a powered, standing zone of the tool whose growth rate is {@code growth}. */
  private List<ZoneCause> causesAt(MicropolisTool tool, DemandView demand, int growth) {
    TownFixture.buildOk(city, tool, X, Y);
    city.getCityMap().setTilePower(X, Y, /* power= */ true);
    FixedOverlay none = new FixedOverlay(0);
    CityOverlays overlays =
        new CityOverlays(
            none,
            none,
            none,
            new FixedOverlay(growth),
            none,
            none,
            new FixedOverlay(200),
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
        .causesAt(X, Y);
  }

  @Test
  void blamesMissingDemandForAHomeThatDoesNotGrow() {
    assertThat(causesAt(MicropolisTool.RESIDENTIAL, new FixedDemand(0, 500, 500), 0))
        .contains(ZoneCause.NO_DEMAND);
  }

  @Test
  void blamesMissingDemandForAShopThatDoesNotGrow() {
    assertThat(causesAt(MicropolisTool.COMMERCIAL, new FixedDemand(500, -10, 500), 0))
        .contains(ZoneCause.NO_DEMAND);
  }

  @Test
  void blamesMissingDemandForAFactoryThatDoesNotGrow() {
    assertThat(causesAt(MicropolisTool.INDUSTRIAL, new FixedDemand(500, 500, 0), -5))
        .contains(ZoneCause.NO_DEMAND);
  }

  @Test
  void doesNotBlameDemandWhereTheKindIsWanted() {
    assertThat(causesAt(MicropolisTool.RESIDENTIAL, new FixedDemand(500, 0, 0), 0))
        .doesNotContain(ZoneCause.NO_DEMAND);
  }

  @Test
  void doesNotBlameDemandForAZoneThatGrows() {
    assertThat(causesAt(MicropolisTool.RESIDENTIAL, new FixedDemand(0, 0, 0), 50))
        .doesNotContain(ZoneCause.NO_DEMAND);
  }
}
