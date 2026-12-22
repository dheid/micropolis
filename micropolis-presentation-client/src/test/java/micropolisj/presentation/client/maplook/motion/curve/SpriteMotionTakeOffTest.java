package micropolisj.presentation.client.maplook.motion.curve;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

class SpriteMotionTakeOffTest {
  private static final int NORTH = 1;
  private static final int FIRST_TAKE_OFF = 11;

  private final SpriteMotion motion = new SpriteMotion();
  private final CurveSprite airplane = new CurveSprite(SpriteKind.AIR, 0, 0, FIRST_TAKE_OFF);

  @Test
  void keepsTheTakeOffPicture() {
    airplane.steps(motion, 2, 6, 0, FIRST_TAKE_OFF).step(motion, 6, 0, 10);
    assertThat(motion.poseOf(airplane, 500))
        .extracting(SpritePose::frame, SpritePose::turnDegrees)
        .containsExactly(10, 0f);
  }

  @Test
  void climbsSteadily() {
    List<Float> altitudes = new ArrayList<>();
    for (int frame : new int[] {11, 10, 9, 3}) {
      airplane.step(motion, 6, 0, frame);
      altitudes.add(motion.poseOf(airplane, 1000).altitude());
    }
    assertThat(altitudes).containsExactly(3f, 3.3f, 3.9f, 4.8f);
  }

  @Test
  void countsTheTakeOffAsHeadingEast() {
    airplane.steps(motion, 8, 6, 0, 9).step(motion, 0, -6, NORTH);
    assertThat(motion.poseOf(airplane, 1000))
        .extracting(SpritePose::frame, SpritePose::turnDegrees)
        .containsExactly(3, -9f);
  }
}
