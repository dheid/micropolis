package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import java.util.List;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.setting.WindowBounds;
import micropolisj.presentation.views.setting.InMemorySettings;
import org.junit.jupiter.api.Test;

class WindowPlacementTest {
  private final UserSettings settings = InMemorySettings.create();
  private final WindowPlacement placement =
      new WindowPlacement(settings, () -> List.of(new Rectangle(0, 0, 1000, 800)));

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
    placement.persist(new Rectangle(10, 20, 600, 400), /* maximized= */ false);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ false));
  }

  @Test
  void persistsTheNormalBoundsOfAMaximizedWindow() {
    placement.track(new Rectangle(10, 20, 600, 400), /* maximized= */ false);
    placement.persist(new Rectangle(0, 0, 1000, 800), /* maximized= */ true);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ true));
  }

  @Test
  void ignoresScreenFillingBoundsAsNormalOnes() {
    placement.setNormalBounds(new Rectangle(10, 20, 600, 400));
    placement.track(new Rectangle(0, 0, 1000, 800), /* maximized= */ false);
    placement.persist(new Rectangle(0, 0, 1000, 800), /* maximized= */ true);

    assertThat(settings.getWindowBounds())
        .isEqualTo(new WindowBounds(10, 20, 600, 400, /* maximized= */ true));
  }
}
