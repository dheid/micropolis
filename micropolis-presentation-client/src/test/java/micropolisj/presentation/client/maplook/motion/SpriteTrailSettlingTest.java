package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

/** The traces need no frame while no sprite makes them and none is left. */
class SpriteTrailSettlingTest {
  private final TrailWorld world = new TrailWorld();

  @Test
  void isSettledWithoutSprites() {
    assertThat(world.getTrails().isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAShipSails() {
    world.with(TrailSprite.ship(100, 108));

    assertThat(world.getTrails().isSettled()).isFalse();
  }

  @Test
  void isNotSettledWhileAHelicopterFlies() {
    world.with(TrailSprite.helicopter(160, 160));

    assertThat(world.getTrails().isSettled()).isFalse();
  }

  @Test
  void isSettledForATrain() {
    world.with(new TrailSprite(SpriteKind.TRA, 100, 80, 108, 80, 1));

    assertThat(world.getTrails().isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileTheFoamLastsAfterTheShipIsGone() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(1);
    world.with();

    assertThat(world.getTrails().isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheFoamIsGone() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(1);
    world.with().getTrails().advance(SpriteTrails.WAKE_MILLIS);

    assertThat(world.getTrails().isSettled()).isTrue();
  }
}
