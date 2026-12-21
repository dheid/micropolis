package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The dust that a helicopter stirs on the ground under it. */
class RotorWashTest {
  private final TrailWorld world = new TrailWorld();

  @Test
  void aHelicopterStirsDustWhileItStandsOverLand() {
    world.with(TrailSprite.helicopter(160, 160)).getTrails().advance(SpriteTrails.WASH_MILLIS);

    assertThat(world.shown()).isNotEmpty();
  }

  @Test
  void aHelicopterStirsNothingBeforeTheFirstRing() {
    world.with(TrailSprite.helicopter(160, 160)).getTrails().advance(SpriteTrails.WASH_MILLIS - 1);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void aHelicopterOverWaterStirsNothing() {
    world
        .flooded()
        .with(TrailSprite.helicopter(160, 160))
        .getTrails()
        .advance(SpriteTrails.WASH_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void theRingWidensWhileItFades() {
    world.with(TrailSprite.helicopter(160, 160)).getTrails().advance(SpriteTrails.WASH_MILLIS);
    float firstRadius = Math.abs(world.pixelX(world.shown().get(0)) - 160);

    world.getTrails().advance(1);
    world.getTrails().advance(SpriteTrails.WASH_MILLIS / 2);
    float laterRadius = Math.abs(world.pixelX(world.shown().get(0)) - 160);

    assertThat(laterRadius).isGreaterThan(firstRadius);
  }
}
