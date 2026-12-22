package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.map.MapToolLayer;
import micropolisj.presentation.client.map.ToolMark;
import org.junit.jupiter.api.Test;

/** The zone tool points at 10,12: a road in row 10 touches the zone, a plant at 12,12 powers it. */
class ToolControllerSiteNeedTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final City city = new ToolOutcomeFixture().getCity();
  private final AtomicReference<ToolTarget> target = new AtomicReference<>();
  private final MapToolLayer view = new MapToolLayer();
  private final ToolController tools =
      new ToolController(view, target::get, fixture.getOutcome(), new ChalkPen(new ChalkBoard()));

  ToolControllerSiteNeedTest() {
    city.getSettings().setMode(GameMode.MODERN);
    target.set(city.getToolTarget());
  }

  private Set<SiteNeed> pointAt(MicropolisTool tool) {
    tools.setTool(tool);
    tools.showAt(X, Y);
    return shown();
  }

  private Set<SiteNeed> shown() {
    return view.getCursor().map(ToolMark::missing).orElseThrow();
  }

  private void layRoad() {
    city.getCityMap().setTile(X, Y - 2, TileConstants.ROADS);
  }

  private void buildPlant() {
    city.getCityMap().setTile(X + 2, Y, TileConstants.POWERPLANT);
  }

  @Test
  void tellsBothNeedsOverEmptyLand() {
    assertThat(pointAt(MicropolisTool.RESIDENTIAL))
        .containsExactlyInAnyOrder(SiteNeed.ROAD, SiteNeed.POWER);
  }

  @Test
  void tellsThePowerBesideARoad() {
    layRoad();

    assertThat(pointAt(MicropolisTool.COMMERCIAL)).containsExactly(SiteNeed.POWER);
  }

  @Test
  void tellsNothingWithARoadAndPower() {
    layRoad();
    buildPlant();

    assertThat(pointAt(MicropolisTool.INDUSTRIAL)).isEmpty();
  }

  @Test
  void tellsNothingOverWater() {
    city.getCityMap().setTile(X, Y, TileConstants.RIVER);

    assertThat(pointAt(MicropolisTool.RESIDENTIAL)).isEmpty();
  }

  @Test
  void tellsNothingWithTheRoadTool() {
    assertThat(pointAt(MicropolisTool.ROADS)).isEmpty();
  }
}
