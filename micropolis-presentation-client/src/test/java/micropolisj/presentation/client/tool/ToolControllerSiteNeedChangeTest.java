package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.presentation.client.chalk.ChalkBoard;
import micropolisj.presentation.client.chalk.ChalkPen;
import micropolisj.presentation.client.map.MapToolLayer;
import micropolisj.presentation.client.map.ToolMark;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** How the needs under the zone tool follow strokes, tools, modes and cities. */
class ToolControllerSiteNeedChangeTest {
  private static final int X = 10;
  private static final int Y = 12;

  private final ToolOutcomeFixture fixture = new ToolOutcomeFixture();
  private final City city = modernCity();
  private final AtomicReference<ToolTarget> target = new AtomicReference<>(city.getToolTarget());
  private final MapToolLayer view = new MapToolLayer();
  private final ToolController tools =
      new ToolController(view, target::get, fixture.getOutcome(), new ChalkPen(new ChalkBoard()));

  private static City modernCity() {
    City city = new ToolOutcomeFixture().getCity();
    city.getSettings().setMode(GameMode.MODERN);
    return city;
  }

  private void pointAtAZone() {
    tools.setTool(MicropolisTool.RESIDENTIAL);
    tools.showAt(X, Y);
  }

  private Set<SiteNeed> shown() {
    return view.getCursor().map(ToolMark::missing).orElseThrow();
  }

  @Test
  void tellsNothingInAClassicCity() {
    city.getSettings().setMode(GameMode.CLASSIC);

    pointAtAZone();

    assertThat(shown()).isEmpty();
  }

  @Test
  void tellsNothingWithTheRuleSwitchedOff() {
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ false);

    pointAtAZone();

    assertThat(shown()).isEmpty();
  }

  @Test
  void tellsNothingWhileAStrokeIsDrawn() {
    pointAtAZone();

    tools.beginAt(X, Y);

    assertThat(shown()).isEmpty();
  }

  @Test
  void tellsTheNeedsAgainAfterAStrokeThatBuiltNothing() {
    city.getBudget().setTotalFunds(0);
    pointAtAZone();
    tools.beginAt(X, Y);

    tools.finishDrawing();

    assertThat(shown()).containsExactlyInAnyOrder(SiteNeed.ROAD, SiteNeed.POWER);
  }

  @Test
  void forgetsTheNeedsWhenAnotherToolIsTakenUp() {
    pointAtAZone();

    tools.setTool(MicropolisTool.ROADS);

    assertThat(shown()).isEmpty();
  }

  @Test
  void letsGoOfAReplacedCity() {
    // a city that the test itself does not hold, unlike the one of the field
    target.set(modernCity().getToolTarget());
    pointAtAZone();
    ReleaseProbe probe = new ReleaseProbe(target.get());
    target.set(modernCity().getToolTarget());

    tools.setTool(MicropolisTool.ROADS);
    tools.showAt(X, Y);

    assertThat(probe.isReleased()).isTrue();
  }
}
