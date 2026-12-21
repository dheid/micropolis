package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;
import org.junit.jupiter.api.Test;

/** Which tools bounce, and for how long. */
class BuildBounceUseTest {
  private static final int TILE_SIZE = 16;
  private static final int VIEW_TILES = 20;
  private static final CityRect ZONE = new CityRect(4, 5, 3, 3);

  private final MapView view = new MapView(120, 100, TILE_SIZE);
  private final BuildFeedback feedback = new BuildFeedback(view, new Random(1));
  private final BounceList bounces = new BounceList();

  BuildBounceUseTest() {
    view.resize(VIEW_TILES * TILE_SIZE, VIEW_TILES * TILE_SIZE);
  }

  @Test
  void bouncesAZone() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);

    assertThat(bounces.bouncesOf(feedback)).hasSize(1);
  }

  @Test
  void bouncesAroundTheZoneStartingSmall() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);

    assertThat(bounces.bouncesOf(feedback))
        .containsExactly(new Bounce(4, 5, 3, 3, BuildBounce.START_SCALE));
  }

  @Test
  void bouncesWhenBulldozing() {
    feedback.applied(MicropolisTool.BULLDOZER, new CityRect(4, 5, 1, 1));

    assertThat(bounces.bouncesOf(feedback)).hasSize(1);
  }

  @Test
  void bouncesAtTheScaleOfItsAge() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.advance(BuildBounce.BOUNCE_MILLIS / 2);

    assertThat(bounces.bouncesOf(feedback).get(0).scale())
        .isEqualTo(BuildBounce.scaleAt(BuildBounce.BOUNCE_MILLIS / 2));
  }

  @Test
  void endsTheBounceWhenItsTimeIsUp() {
    feedback.applied(MicropolisTool.RESIDENTIAL, ZONE);
    feedback.advance(BuildBounce.BOUNCE_MILLIS);

    assertThat(bounces.bouncesOf(feedback)).isEmpty();
  }

  @Test
  void bouncesNothingForARoadStroke() {
    feedback.applied(MicropolisTool.ROADS, new CityRect(4, 5, 5, 1));

    assertThat(bounces.bouncesOf(feedback)).isEmpty();
  }

  @Test
  void bouncesNothingForAWireStroke() {
    feedback.applied(MicropolisTool.WIRE, new CityRect(4, 5, 1, 1));

    assertThat(bounces.bouncesOf(feedback)).isEmpty();
  }

  @Test
  void bouncesNothingForAHugeArea() {
    feedback.applied(MicropolisTool.BULLDOZER, new CityRect(0, 0, 12, 12));

    assertThat(bounces.bouncesOf(feedback)).isEmpty();
  }

  @Test
  void bouncesNothingForAToolThatChangesNothing() {
    feedback.applied(MicropolisTool.QUERY, new CityRect(4, 5, 1, 1));

    assertThat(bounces.bouncesOf(feedback)).isEmpty();
  }

  @Test
  void keepsTheNewestBouncesWhenThereAreTooMany() {
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(0, 0, 3, 3));
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(3, 0, 3, 3));
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(6, 0, 3, 3));
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(9, 0, 3, 3));
    feedback.applied(MicropolisTool.RESIDENTIAL, new CityRect(12, 0, 3, 3));

    assertThat(bounces.bouncesOf(feedback)).hasSize(BuildFeedback.MAX_BOUNCES);
  }
}
