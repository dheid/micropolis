package micropolisj.presentation.client.maplook.motion.curve;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

class SpriteMotionHeadingTest {
  private static final int NORTH = 1;
  private static final int NORTH_EAST = 2;
  private static final int EAST = 3;
  private static final int NORTH_WEST = 8;

  private final SpriteMotion motion = new SpriteMotion();

  @Test
  void turnsOnWhereTheStepBeforeEnded() {
    CurveSprite helicopter = new CurveSprite(SpriteKind.COP, 0, 0, NORTH);
    helicopter.steps(motion, 6, 0, -8, NORTH).step(motion, 8, 0, EAST);
    float end = angle(motion.poseOf(helicopter, 1000));
    helicopter.step(motion, 8, 0, EAST);
    assertThat(angle(motion.poseOf(helicopter, 0))).isEqualTo(end);
  }

  @Test
  void showsTheNearestHeadingAndTheRestAsATurn() {
    CurveSprite helicopter = new CurveSprite(SpriteKind.COP, 0, 0, NORTH);
    helicopter.steps(motion, 6, 0, -8, NORTH).steps(motion, 2, 8, 0, EAST);
    assertThat(motion.poseOf(helicopter, 1000))
        .extracting(SpritePose::frame, SpritePose::turnDegrees)
        .containsExactly(NORTH_EAST, -9f);
  }

  @Test
  void passesThroughTheAnglesBetween() {
    CurveSprite helicopter = new CurveSprite(SpriteKind.COP, 0, 0, NORTH);
    helicopter.steps(motion, 6, 0, -8, NORTH);
    List<Float> angles = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
      helicopter.step(motion, 8, 0, EAST);
      angles.add(angle(motion.poseOf(helicopter, 500)));
    }
    assertThat(angles).containsExactly(9f, 27f, 45f, 63f, 81f);
  }

  @Test
  void turnsFromNorthWestToNorthTheShortWay() {
    CurveSprite ship = new CurveSprite(SpriteKind.SHI, 0, 0, NORTH_WEST);
    ship.steps(motion, 5, -8, -8, NORTH_WEST).steps(motion, 2, 0, -8, NORTH);
    assertThat(motion.poseOf(ship, 1000))
        .extracting(SpritePose::frame, SpritePose::turnDegrees)
        .containsExactly(NORTH, -22.5f);
  }

  @Test
  void keepsThePictureOfOtherKinds() {
    CurveSprite train = new CurveSprite(SpriteKind.TRA, 0, 0, 1);
    train.steps(motion, 3, 8, 0, 1).step(motion, 0, 8, 2);
    assertThat(motion.poseOf(train, 500))
        .extracting(SpritePose::frame, SpritePose::turnDegrees)
        .containsExactly(2, 0f);
  }

  private static float angle(SpritePose pose) {
    float degrees = (pose.frame() - 1) * 45f + pose.turnDegrees();
    return degrees < 0 ? degrees + 360 : degrees;
  }
}
