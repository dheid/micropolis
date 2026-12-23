package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The ring of foam and the dust that the monster raises with its steps. */
class MonsterStepsTest {
  private static final int STEP = MonsterSteps.STEP_UNITS;

  private final DisasterWorld world = new DisasterWorld();

  @Test
  void aStepIsSixteenSpriteUnitsLong() {
    assertThat(MonsterSteps.STEP_UNITS).isEqualTo(16);
  }

  @Test
  void aMonsterThatDoesNotMoveStirsNothing() {
    world.flooded().with(DisasterWorld.monster(100, 100)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).isEmpty();
  }

  @Test
  void aMonsterThatMovedLessThanAStepStirsNothing() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP - 1)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).isEmpty();
  }

  @Test
  void aStepOverWaterMakesARingOfFoam() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).hasSize(MonsterSteps.RING_DOTS);
  }

  @Test
  void aStepOverLandRaisesDust() {
    world.with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).hasSize(MonsterSteps.DUST_DOTS);
  }

  @Test
  void aStepStirsTheGroundAtTheFeetBelowTheMiddleOfThePicture() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps()).stream().mapToDouble(world::tileY).average())
        .hasValueCloseTo((160 + 7) / 16.0, within(0.01));
  }

  @Test
  void foamAndDustHaveOtherColors() {
    world.flooded().with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);
    int foam = rgbOf(DisasterWorld.shown(world.getSteps()));
    DisasterWorld dry = new DisasterWorld();
    dry.with(DisasterWorld.monster(100, 100 + STEP)).getSteps().advance(50);

    assertThat(rgbOf(DisasterWorld.shown(dry.getSteps()))).isNotEqualTo(foam);
  }

  @Test
  void aLongWayMakesAStepForEverySixteenUnits() {
    world.flooded().with(DisasterWorld.monster(100, 100 + 2 * STEP)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).hasSize(2 * MonsterSteps.RING_DOTS);
  }

  @Test
  void anotherSpriteStirsNothing() {
    world.flooded().with(DisasterWorld.tornadoAt(100, 160)).getSteps().advance(50);

    assertThat(DisasterWorld.shown(world.getSteps())).isEmpty();
  }

  private static int rgbOf(List<Puff> dots) {
    return dots.get(0).argb() & 0xFFFFFF;
  }
}
