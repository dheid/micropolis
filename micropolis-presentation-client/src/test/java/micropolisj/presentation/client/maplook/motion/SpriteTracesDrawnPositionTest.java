package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

/** Traces start where a sprite is drawn, which on a curve is not where the simulation has it. */
class SpriteTracesDrawnPositionTest {
  private static final int STEP_MILLIS = 100;

  @Test
  void theWakeStartsBehindTheDrawnShip() {
    TrailWorld world = new TrailWorld().drawnBy(DrawnAside.aside(-20));

    world.with(TrailSprite.ship(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown())
        .isNotEmpty()
        .allSatisfy(foam -> assertThat(world.pixelX(foam)).isLessThan(88));
  }

  @Test
  void theDebrisCirclesTheDrawnTornado() {
    DisasterWorld world = new DisasterWorld().drawnBy(DrawnAside.aside(64));
    world.with(DisasterWorld.tornadoAt(160, 160)).getDebris().advance(STEP_MILLIS);

    assertThat(DisasterWorld.shown(world.getDebris()))
        .isNotEmpty()
        .allSatisfy(
            dot -> assertThat(world.tileX(dot)).isCloseTo(14, within(TornadoDebris.RADIUS_TILES)));
  }
}
