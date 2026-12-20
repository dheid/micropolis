package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The debris needs no frame while no tornado blows, and no dot outlives it. */
class TornadoDebrisSettlingTest {
  private static final int CENTER_UNITS = 168;

  private final DisasterWorld world = new DisasterWorld();

  @Test
  void noDotIsLeftOneHundredMillisecondsAfterTheTornadoIsGone() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);
    world.with().getDebris().advance(100);

    assertThat(DisasterWorld.shown(world.getDebris())).isEmpty();
  }

  @Test
  void anotherSpriteGetsNoDebris() {
    world.with(DisasterWorld.monster(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);

    assertThat(DisasterWorld.shown(world.getDebris())).isEmpty();
  }

  @Test
  void isSettledWithoutATornado() {
    assertThat(world.getDebris().isSettled()).isTrue();
  }

  @Test
  void isNotSettledWhileATornadoBlows() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS));

    assertThat(world.getDebris().isSettled()).isFalse();
  }
}
