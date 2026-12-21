package micropolisj.presentation.client.settingspanel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EffectListHeightTest {
  private static final int TALL_SCREEN = 1000;
  private static final int SMALL_SCREEN = 340;
  private static final int VERY_TALL_SCREEN = 5000;

  @Test
  @DisplayName("a small screen keeps the least height")
  void smallScreenKeepsMinimum() {
    assertThat(EffectListHeight.forAvailableHeight(SMALL_SCREEN))
        .isEqualTo(EffectListHeight.MINIMUM);
  }

  @Test
  @DisplayName("a tall screen gives the list more than the least height")
  void tallScreenGrowsTheList() {
    assertThat(EffectListHeight.forAvailableHeight(TALL_SCREEN))
        .isGreaterThan(EffectListHeight.MINIMUM);
  }

  @Test
  @DisplayName("the list leaves a fifth of the screen and the rest of the dialog free")
  void leavesRoomForTheRest() {
    assertThat(EffectListHeight.forAvailableHeight(TALL_SCREEN))
        .isLessThanOrEqualTo(TALL_SCREEN * 4 / 5 - EffectListHeight.REST_OF_DIALOG);
  }

  @Test
  @DisplayName("a taller screen never gives a shorter list")
  void growsWithTheScreen() {
    assertThat(EffectListHeight.forAvailableHeight(TALL_SCREEN + 100))
        .isGreaterThanOrEqualTo(EffectListHeight.forAvailableHeight(TALL_SCREEN));
  }

  @Test
  @DisplayName("a very tall screen does not make the dialog taller than its greatest height")
  void capsTheDialog() {
    assertThat(
            EffectListHeight.forAvailableHeight(VERY_TALL_SCREEN) + EffectListHeight.REST_OF_DIALOG)
        .isLessThanOrEqualTo(EffectListHeight.MAX_DIALOG_HEIGHT);
  }
}
