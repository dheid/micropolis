package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

/** What the ship, the airplane and the train leave behind them. */
class SpriteTrailsTest {
  private static final int STEP_MILLIS = 100;

  private final TrailWorld world = new TrailWorld();

  @Test
  void aShipThatMovedLeavesFoamBehindIt() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isNotEmpty();
  }

  @Test
  void aShipLeavesNothingAheadOfIt() {
    world.with(TrailSprite.ship(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown())
        .isNotEmpty()
        .allSatisfy(foam -> assertThat(world.pixelX(foam)).isLessThan(108));
  }

  @Test
  void aShipThatDoesNotMoveLeavesNothing() {
    world.with(TrailSprite.ship(108, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void anAirplaneOnTheGroundLeavesNothing() {
    TrailSprite parked = new TrailSprite(SpriteKind.AIR, 100, 80, 108, 80, 12);

    world.with(parked).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void aTrainLeavesNothing() {
    TrailSprite train = new TrailSprite(SpriteKind.TRA, 100, 80, 108, 80, 1);

    world.with(train).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void anAirplaneInFlightLeavesADotForEveryStep() {
    world.with(TrailSprite.airplane(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).hasSize(8 / SpriteTrails.TRAIL_STEP);
  }

  @Test
  void aSpriteThatJumpedAcrossTheMapLeavesNoLine() {
    world.with(TrailSprite.airplane(40, 200)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void aHiddenSpriteLeavesNothing() {
    TrailSprite gone = new TrailSprite(SpriteKind.SHI, 100, 80, 108, 80, 0);

    world.with(gone).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown()).isEmpty();
  }

  @Test
  void theTrailFollowsTheGlidingSpriteAndNotItsEnd() {
    world.glidedTo(500).with(TrailSprite.ship(100, 108)).getTrails().advance(STEP_MILLIS);

    assertThat(world.shown())
        .isNotEmpty()
        .allSatisfy(foam -> assertThat(world.pixelX(foam)).isLessThan(104));
  }
}
