package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** How the traces of the sprites grow faint and vanish. */
class SpriteTrailFadeTest {
  private static final int SECOND = 1000;

  private final TrailWorld world = new TrailWorld();

  private static int alphaOfFirstFoamAfter(int millis) {
    TrailWorld sea = new TrailWorld();
    sea.with(TrailSprite.ship(100, 108)).getTrails().advance(1);
    sea.getTrails().advance(millis - 1);
    return sea.shown().get(0).alpha();
  }

  @Test
  void aWakeIsMoreTransparentAfterTwoSecondsThanAfterOne() {
    int afterOne = alphaOfFirstFoamAfter(SECOND);

    assertThat(alphaOfFirstFoamAfter(2 * SECOND)).isLessThan(afterOne);
  }

  @Test
  void aWakeIsGoneAfterItsLife() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(1);
    world.getTrails().advance(SpriteTrails.WAKE_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void theTrailOfAnAirplaneLastsLongerThanAWake() {
    world.with(TrailSprite.airplane(100, 108)).getTrails().advance(1);
    world.getTrails().advance(SpriteTrails.WAKE_MILLIS);

    assertThat(world.shown()).isNotEmpty();
  }

  @Test
  void theTrailOfAnAirplaneIsGoneAfterItsLife() {
    world.with(TrailSprite.airplane(100, 108)).getTrails().advance(1);
    world.getTrails().advance(SpriteTrails.TRAIL_MILLIS);

    assertThat(world.shown()).isEmpty();
  }
}
