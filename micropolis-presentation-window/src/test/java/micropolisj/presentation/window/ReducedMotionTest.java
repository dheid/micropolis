package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import com.formdev.flatlaf.util.Animator;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.subsystem.platform.InterfaceLook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** "Turn Off Shaking and Blinking" also stops the animations of the look and feel. */
class ReducedMotionTest {

  @AfterEach
  void restore() {
    InterfaceLook.reduceMotion(false);
  }

  private static boolean animatesAfterApplying(boolean reducedMotion) {
    GameFixture game = new GameFixture();
    GameOptions options =
        PreferencesFixture.preferencesOf(game).currentOptions().withReducedMotion(reducedMotion);
    PreferencesFixture.preferencesOf(game).apply(options);
    return Animator.useAnimation();
  }

  @Test
  void reducedMotionSwitchesAnimationsOff() {
    assertThat(animatesAfterApplying(true)).isFalse();
  }

  @Test
  void animationsReturnWithoutReducedMotion() {
    InterfaceLook.reduceMotion(true);

    assertThat(animatesAfterApplying(false)).isTrue();
  }
}
