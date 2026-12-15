package micropolisj.presentation.views.setting;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.PreferenceStore;
import org.junit.jupiter.api.Test;

/** Window bounds in the preferences. */
class WindowBoundsStorageTest {
  private static final String X = "window_x";
  private static final String Y = "window_y";
  private static final String WIDTH = "window_width";
  private static final String HEIGHT = "window_height";

  private final PreferenceStore prefs = new FakePreferenceStore();

  @Test
  void loadReturnsEmptyWhenNothingWasStored() {
    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void savedBoundsRoundTripThroughPreferences() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, /* maximized= */ true);

    bounds.saveTo(prefs);

    assertThat(WindowBounds.loadFrom(prefs)).contains(bounds);
  }

  @Test
  void loadDefaultsMaximizedToFalseWhenKeyIsAbsent() {
    prefs.putInt(X, 10);
    prefs.putInt(Y, 20);
    prefs.putInt(WIDTH, 1200);
    prefs.putInt(HEIGHT, 800);

    assertThat(WindowBounds.loadFrom(prefs))
        .contains(new WindowBounds(10, 20, 1200, 800, /* maximized= */ false));
  }

  @Test
  void loadReturnsEmptyWhenWidthIsTooSmall() {
    prefs.putInt(X, 10);
    prefs.putInt(Y, 20);
    prefs.putInt(WIDTH, 100);
    prefs.putInt(HEIGHT, 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenHeightIsTooSmall() {
    prefs.putInt(X, 10);
    prefs.putInt(Y, 20);
    prefs.putInt(WIDTH, 1200);
    prefs.putInt(HEIGHT, 100);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenWidthIsExcessivelyLarge() {
    prefs.putInt(X, 10);
    prefs.putInt(Y, 20);
    prefs.putInt(WIDTH, 100_000);
    prefs.putInt(HEIGHT, 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenPositionKeysAreMissing() {
    prefs.putInt(WIDTH, 1200);
    prefs.putInt(HEIGHT, 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }
}
