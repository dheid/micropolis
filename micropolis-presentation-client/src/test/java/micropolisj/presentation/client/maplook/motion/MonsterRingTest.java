package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** How the ring of foam widens and fades. */
class MonsterRingTest {
  private static final int STEP = MonsterSteps.STEP_UNITS;

  private final DisasterWorld world = new DisasterWorld();

  @Test
  void theRingWidensToTwoTilesAndNoFarther() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);
    world.getSteps().advance(MonsterSteps.RING_MILLIS - 100);

    assertThat(DisasterWorld.shown(world.getSteps()))
        .isNotEmpty()
        .allSatisfy(
            dot -> assertThat(distanceToStep(dot)).isBetween(1.0f, MonsterSteps.RING_TILES));
  }

  @Test
  void theRingFadesAsItWidens() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);
    int young = DisasterWorld.shown(world.getSteps()).get(0).alpha();
    world.getSteps().advance(500);

    assertThat(DisasterWorld.shown(world.getSteps()).get(0).alpha()).isLessThan(young);
  }

  @Test
  void theRingIsGoneWithinEightHundredMilliseconds() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(1);
    world.with().getSteps().advance(800);

    assertThat(DisasterWorld.shown(world.getSteps())).isEmpty();
  }

  private float distanceToStep(Puff dot) {
    float stepX = (100 + STEP) / 16f;
    float stepY = (160 + 7) / 16f;
    return (float) Math.hypot(world.tileX(dot) - stepX, world.tileY(dot) - stepY);
  }
}
