package micropolisj.gui;

import java.awt.Rectangle;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import micropolisj.gui.setting.UserSettings;
import micropolisj.gui.setting.WindowBounds;
import org.jspecify.annotations.Nullable;

/** Remembers where the main window was, across sessions. */
final class WindowPlacement {
  private final UserSettings settings;
  private final Supplier<List<Rectangle>> screens;
  // bounds of the window while it is not maximized; restored when the window is maximized
  private @Nullable Rectangle normalBounds;

  /**
   * @param screens supplies the usable area of every screen
   */
  WindowPlacement(UserSettings settings, Supplier<List<Rectangle>> screens) {
    this.settings = settings;
    this.screens = screens;
  }

  /** The placement of the previous session, if it can still be seen. */
  Optional<WindowBounds> restorable() {
    return Optional.ofNullable(settings.getWindowBounds())
        .filter(bounds -> bounds.isVisibleOnAny(screens.get()));
  }

  void track(Rectangle bounds, boolean maximized) {
    // On some window managers (e.g. X11) the resize event for maximizing arrives before the
    // window state changes, so the flag alone would record the maximized size as "normal".
    if (!maximized && !WindowBounds.coversAny(bounds, screens.get())) {
      normalBounds = bounds;
    }
  }

  /** Remembers the current bounds as the ones to return to from a maximized window. */
  void startFrom(Rectangle bounds) {
    normalBounds = bounds;
  }

  void persist(Rectangle current, boolean maximized) {
    Rectangle bounds = !maximized || normalBounds == null ? current : normalBounds;
    settings.setWindowBounds(
        new WindowBounds(bounds.x, bounds.y, bounds.width, bounds.height, maximized));
    settings.store();
  }
}
