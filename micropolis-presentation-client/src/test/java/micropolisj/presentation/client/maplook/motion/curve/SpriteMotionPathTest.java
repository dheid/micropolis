package micropolisj.presentation.client.maplook.motion.curve;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

class SpriteMotionPathTest {
  private static final int EAST = 3;
  private static final int SOUTH = 5;

  private final SpriteMotion motion = new SpriteMotion();

  @Test
  void continuesWhereTheStepBeforeEnded() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, EAST);
    ship.steps(motion, 3, 8, 0, EAST);
    SpritePose end = motion.poseOf(ship, 1000);
    ship.step(motion, 0, 8, SOUTH);
    assertThat(motion.poseOf(ship, 0)).isEqualTo(end);
  }

  @Test
  void movesAStraightCourseByItsStep() {
    CurveSprite airplane = new CurveSprite(SpriteKind.AIR, 0, 0, EAST);
    airplane.steps(motion, 10, 6, 0, EAST);
    float before = motion.poseOf(airplane, 500).x();
    airplane.step(motion, 6, 0, EAST);
    assertThat(motion.poseOf(airplane, 500).x() - before).isEqualTo(6f);
  }

  @Test
  void roundsACorner() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, EAST);
    ship.steps(motion, 8, 8, 0, EAST).steps(motion, 2, 0, 8, SOUTH);
    SpritePose pose = motion.poseOf(ship, 1000);
    assertThat(pose)
        .satisfies(
            p -> assertThat(p.x()).isStrictlyBetween(40f, 64f),
            p -> assertThat(p.y()).isStrictlyBetween(0f, 16f));
  }

  @Test
  void doesNotGlideAcrossAJump() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, EAST);
    ship.steps(motion, 3, 8, 0, EAST).step(motion, 500, 0, EAST);
    assertThat(motion.poseOf(ship, 0).x()).isEqualTo(524f);
  }

  @Test
  void reachesThePlaceOfAStandingSprite() {
    CurveSprite tornado = new CurveSprite(SpriteKind.TOR, 0, 0, 1);
    tornado.steps(motion, 3, 8, 8, 1).steps(motion, 8, 0, 0, 1);
    assertThat(motion.poseOf(tornado, 1000)).isEqualTo(new SpritePose(24, 24, 1, 0, 0));
  }

  @Test
  void keepsTheMonsterOnWhatItTramples() {
    CurveSprite monster = new CurveSprite(SpriteKind.GOD, 0, 0, 1);
    monster.steps(motion, 3, 8, 0, 1).step(motion, 0, 7, 2);
    assertThat(motion.poseOf(monster, 333)).isEqualTo(new SpritePose(24, 2, 2, 0, 0));
  }

  @Test
  void glidesASpriteWithoutHistory() {
    CurveSprite helicopter = new CurveSprite(SpriteKind.COP, 0, 0, EAST);
    helicopter.step(new SpriteMotion(), 8, 4, EAST);
    assertThat(motion.poseOf(helicopter, 500)).isEqualTo(new SpritePose(4, 2, EAST, 0, 8));
  }

  @Test
  void drawsNothingForASpriteThatVanished() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, EAST);
    ship.steps(motion, 3, 8, 0, EAST).vanish();
    assertThat(motion.poseOf(ship, 500).frame()).isZero();
  }

  @Test
  void forgetsASpriteThatIsGone() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, EAST);
    ship.steps(motion, 3, 8, 0, EAST).step(motion, 0, 0, 0).step(motion, 8, 0, EAST);
    assertThat(motion.poseOf(ship, 0).x()).isEqualTo(24f);
  }
}
