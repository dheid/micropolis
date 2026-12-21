package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The steps need no frame while no monster walks and no ring or dust is left. */
class MonsterStepsSettlingTest {
  private static final int STEP = MonsterSteps.STEP_UNITS;

  private final DisasterWorld world = new DisasterWorld();

  @Test
  void isSettledWithoutAMonster() {
    assertThat(world.getSteps().isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileAMonsterWalks() {
    world.with(DisasterWorld.monster(100, 100));

    assertThat(world.getSteps().isSettled()).isFalse();
  }

  @Test
  void isNotSettledWhileTheRingLastsAfterTheMonsterIsGone() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);
    world.with();

    assertThat(world.getSteps().isSettled()).isFalse();
  }

  @Test
  void isSettledOnceTheRingIsGone() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(1);
    world.with().getSteps().advance(MonsterSteps.RING_MILLIS);

    assertThat(world.getSteps().isSettled()).isTrue();
  }
}
