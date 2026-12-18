package micropolisj.presentation.client.setting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class WindowPlacementTest {
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final WindowPlacement placement =
      new WindowPlacement(settings, () -> List.of(new ScreenArea(0, 0, 1000, 800)));

  @Test
  void restoresNothingOnTheFirstStart() {
    assertThat(placement.restorable()).isEmpty();
  }

  @Test
  void restoresNothingThatNoScreenShows() {
    settings.setWindowBounds(new WindowBounds(5000, 5000, 600, 400, /* maximized= */ false));

    assertThat(placement.restorable()).isEmpty();
  }

  @Test
  void persistsTheCurrentBoundsOfANormalWindow() {
    placement.persist(new ScreenArea(10, 20, 600, 400), /* maximized= */ false);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ false));
  }

  @Test
  void persistsTheNormalBoundsOfAMaximizedWindow() {
    placement.track(new ScreenArea(10, 20, 600, 400), /* maximized= */ false);
    placement.persist(new ScreenArea(0, 0, 1000, 800), /* maximized= */ true);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ true));
  }

  @Test
  void ignoresScreenFillingBoundsAsNormalOnes() {
    placement.setNormalBounds(new ScreenArea(10, 20, 600, 400));
    placement.track(new ScreenArea(0, 0, 1000, 800), /* maximized= */ false);
    placement.persist(new ScreenArea(0, 0, 1000, 800), /* maximized= */ true);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ true));
  }
}
