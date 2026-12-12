package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Rectangle;
import java.util.List;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Window bounds are persisted in preferences so the window can be restored on the next start. */
class WindowBoundsTest {

  private static final Rectangle SCREEN = new Rectangle(0, 0, 1920, 1080);

  private Preferences prefs;

  @BeforeEach
  void setUp() throws Exception {
    prefs = Preferences.userRoot().node("micropolisj-test-windowbounds");
    prefs.clear();
    prefs.flush();
  }

  @AfterEach
  void tearDown() throws Exception {
    prefs.removeNode();
    prefs.flush();
  }

  @Test
  void loadReturnsEmptyWhenNothingWasStored() {
    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void savedBoundsRoundTripThroughPreferences() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, true);

    bounds.saveTo(prefs);

    assertThat(WindowBounds.loadFrom(prefs)).contains(bounds);
  }

  @Test
  void loadDefaultsMaximizedToFalseWhenKeyIsAbsent() {
    prefs.putInt("window_x", 10);
    prefs.putInt("window_y", 20);
    prefs.putInt("window_width", 1200);
    prefs.putInt("window_height", 800);

    assertThat(WindowBounds.loadFrom(prefs)).contains(new WindowBounds(10, 20, 1200, 800, false));
  }

  @Test
  void loadReturnsEmptyWhenWidthIsTooSmall() {
    prefs.putInt("window_x", 10);
    prefs.putInt("window_y", 20);
    prefs.putInt("window_width", 100);
    prefs.putInt("window_height", 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenHeightIsTooSmall() {
    prefs.putInt("window_x", 10);
    prefs.putInt("window_y", 20);
    prefs.putInt("window_width", 1200);
    prefs.putInt("window_height", 100);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenWidthIsExcessivelyLarge() {
    prefs.putInt("window_x", 10);
    prefs.putInt("window_y", 20);
    prefs.putInt("window_width", 100_000);
    prefs.putInt("window_height", 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void loadReturnsEmptyWhenPositionKeysAreMissing() {
    prefs.putInt("window_width", 1200);
    prefs.putInt("window_height", 800);

    assertThat(WindowBounds.loadFrom(prefs)).isEmpty();
  }

  @Test
  void boundsFullyOnScreenAreVisible() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isTrue();
  }

  @Test
  void boundsCompletelyOffScreenAreNotVisible() {
    WindowBounds bounds = new WindowBounds(5000, 5000, 1200, 800, false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isFalse();
  }

  @Test
  void boundsWithOnlyASliverOnScreenAreNotVisible() {
    WindowBounds bounds = new WindowBounds(1910, 50, 1200, 800, false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isFalse();
  }

  @Test
  void boundsPartlyOnScreenWithEnoughVisibleAreaAreVisible() {
    WindowBounds bounds = new WindowBounds(1800, 50, 1200, 800, false);

    assertThat(bounds.isVisibleOnAny(List.of(SCREEN))).isTrue();
  }

  @Test
  void boundsAreNotVisibleWithoutAnyScreen() {
    WindowBounds bounds = new WindowBounds(100, 50, 1200, 800, false);

    assertThat(bounds.isVisibleOnAny(List.of())).isFalse();
  }

  @Test
  void boundsOnSecondScreenAreVisible() {
    Rectangle secondScreen = new Rectangle(1920, 0, 1920, 1080);
    WindowBounds bounds = new WindowBounds(2000, 50, 1200, 800, false);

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
