package micropolisj.presentation.client.maplook.motion.curve;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

/** An aircraft that swings between two headings, because its course lies between them. */
class SpriteMotionStraightTest {
  private static final int NORTH_EAST = 2;
  private static final int EAST = 3;

  private final SpriteMotion motion = new SpriteMotion();
  private final CurveSprite airplane = new CurveSprite(SpriteKind.AIR, 0, 0, EAST);

  /** One swing as the simulation makes it, five steps on each heading. */
  private void swing() {
    airplane.steps(motion, 5, 8, 0, EAST).steps(motion, 5, 6, -6, NORTH_EAST);
  }

  private float angle() {
    SpritePose pose = motion.poseOf(airplane, 1000);
    return (pose.frame() - 1) * 45f + pose.turnDegrees();
  }

  @Test
  void isDrawnWithOneSteadyAngle() {
    swing();
    swing();
    swing();
    Set<Float> angles = new HashSet<>();

    for (int i = 0; i < 5; i++) {
      airplane.step(motion, 8, 0, EAST);
      angles.add(angle());
    }

    assertThat(angles).containsExactly(67.5f);
  }

  @Test
  void isDrawnOnAStraightLine() {
    swing();
    swing();
    swing();
    SpritePose from = motion.poseOf(airplane, 1000);
    airplane.steps(motion, 5, 8, 0, EAST);
    SpritePose middle = motion.poseOf(airplane, 1000);

    // half of the ten steps east by 70 and north by 30, and nothing aside
    assertThat(Math.abs((middle.x() - from.x()) * 30 / 70 + (middle.y() - from.y())))
        .isLessThan(0.1f);
  }

  @Test
  void takesTheNewHeadingOnceItStaysThere() {
    swing();
    swing();

    airplane.steps(motion, 30, 8, 0, EAST);

    assertThat(angle()).isEqualTo(90f);
  }
}
