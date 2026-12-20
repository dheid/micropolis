package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The dust and debris that circle a tornado. */
class TornadoDebrisTest {
  /** The tornado stands in the middle of tile 10, 10. */
  private static final int CENTER_UNITS = 10 * 16 + 8;

  private static final float CENTER_TILE = CENTER_UNITS / 16f;

  private final DisasterWorld world = new DisasterWorld();

  @Test
  void aTornadoIsCircledByFourAndTwentyDots() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);

    assertThat(DisasterWorld.shown(world.getDebris())).hasSize(TornadoDebris.DEBRIS);
  }

  @Test
  void theNumberOfDebrisDotsIsFourAndTwenty() {
    assertThat(TornadoDebris.DEBRIS).isEqualTo(24);
  }

  @Test
  void everyDotStaysWithinOneAndAHalfTilesOfTheTornado() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(730);

    assertThat(DisasterWorld.shown(world.getDebris()))
        .isNotEmpty()
        .allSatisfy(dot -> assertThat(distanceToTornado(dot)).isLessThanOrEqualTo(1.5f));
  }

  @Test
  void theDotsReachOutToTheRadius() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(730);

    assertThat(DisasterWorld.shown(world.getDebris()))
        .anySatisfy(dot -> assertThat(distanceToTornado(dot)).isGreaterThan(1.0f));
  }

  @Test
  void theDotsCircleTheTornado() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);
    List<Puff> before = DisasterWorld.shown(world.getDebris());
    world.getDebris().advance(300);

    assertThat(DisasterWorld.shown(world.getDebris())).isNotEqualTo(before);
  }

  @Test
  void theDotsDoNotAllHaveTheSamePlace() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);

    assertThat(DisasterWorld.shown(world.getDebris())).doesNotHaveDuplicates();
  }

  @Test
  void theDotsFollowTheTornado() {
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS, CENTER_UNITS)).getDebris().advance(50);
    world.with(DisasterWorld.tornadoAt(CENTER_UNITS + 64, CENTER_UNITS));

    assertThat(DisasterWorld.shown(world.getDebris()))
        .isNotEmpty()
        .allSatisfy(dot -> assertThat(world.tileX(dot)).isGreaterThan(CENTER_TILE + 2.5f));
  }

  private float distanceToTornado(Puff dot) {
    return (float) Math.hypot(world.tileX(dot) - CENTER_TILE, world.tileY(dot) - CENTER_TILE);
  }
}
