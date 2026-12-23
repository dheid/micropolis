package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Where the traces start on the pictures of the sprites. */
class SpriteTrailPlaceTest {
  private static final int STEP_MILLIS = 100;

  private final TrailWorld world = new TrailWorld();

  @Test
  void theFoamStartsAtTheSternOfTheShip() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown())
        .isNotEmpty()
        .allSatisfy(foam ->
            assertThat(world.pixelX(foam) + foam.size() / 2).isLessThanOrEqualTo(108 - 18 + 1));
  }

  @Test
  void theTrailStartsAtTheTailOfTheAirplane() {
    world.with(TrailSprite.airplane(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown())
        .isNotEmpty()
        .allSatisfy(dot ->
            assertThat(world.pixelX(dot) + dot.size() / 2).isLessThanOrEqualTo(108 - 18 + 1));
  }
}
