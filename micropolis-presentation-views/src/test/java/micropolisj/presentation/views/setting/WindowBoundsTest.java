package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Whether window bounds are usable on the screens. */
class WindowBoundsTest {
  private static final Rectangle SCREEN = new Rectangle(0, 0, 1920, 1080);

  @Test
  void boundsFullyOnScreenAreVisible() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isTrue();
  }

  @Test
  void boundsCompletelyOffScreenAreNotVisible() {
    WindowBounds bounds = new WindowBounds(5000, 5000, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isFalse();
  }

  @Test
  void boundsWithOnlyASliverOnScreenAreNotVisible() {
    WindowBounds bounds = new WindowBounds(1910, 50, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isFalse();
  }

  @Test
  void boundsPartlyOnScreenWithEnoughVisibleAreaAreVisible() {
    WindowBounds bounds = new WindowBounds(1800, 50, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isTrue();
  }

  @Test
  void boundsAreNotVisibleWithoutAnyScreen() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of())).isFalse();
  }

  @Test
  void boundsOnSecondScreenAreVisible() {
    Rectangle secondScreen = new Rectangle(1920, 0, 1920, 1080);
    WindowBounds bounds = new WindowBounds(2000, 50, 1200, 800, /* maximized= */ false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN, secondScreen))).isTrue();
  }

  @Test
  void boundsCoveringTheWholeScreenLookMaximized() {
    assertThat(WindowBounds.coversAny(new Rectangle(0, 0, 1920, 1080), List.of(SCREEN))).isTrue();
  }

  @Test
  void boundsSmallerThanTheScreenDoNotLookMaximized() {
    assertThat(WindowBounds.coversAny(new Rectangle(100, 50, 1200, 800), List.of(SCREEN)))
        .isFalse();
  }

  @Test
  void boundsDoNotLookMaximizedWithoutAnyScreen() {
    assertThat(WindowBounds.coversAny(new Rectangle(0, 0, 1920, 1080), List.of())).isFalse();
  }
}
