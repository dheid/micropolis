package micropolisj.presentation.window;

import java.awt.Rectangle;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.setting.WindowBounds;
import micropolisj.presentation.views.setting.WindowScreens;
import org.jspecify.annotations.Nullable;

/** Remembers where the main window was, across sessions. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class WindowPlacement {
  private final UserSettings settings;
  // supplies the usable area of every screen
  private final Supplier<List<Rectangle>> screens;

  // bounds of the window while it is not maximized; restored when the window is maximized
  /** The bounds to return to from a maximized window. */
  @Setter(AccessLevel.PACKAGE)
  private @Nullable Rectangle normalBounds;

  /** The placement of the previous session, if it can still be seen. */
  Optional<WindowBounds> restorable() {
    return Optional.ofNullable(settings.getWindowBounds())
        .filter(bounds -> WindowScreens.isVisibleOnAny(bounds, screens.get()));
  }

  void track(Rectangle bounds, boolean maximized) {
    // On some window managers (e.g. X11) the resize event for maximizing arrives before the
    // window state changes, so the flag alone would record the maximized size as "normal".
    if (!maximized && !WindowScreens.coversAny(bounds, screens.get())) {
      normalBounds = bounds;
    }
  }

  void persist(Rectangle current, boolean maximized) {
    Rectangle bounds = !maximized || normalBounds == null ? current : normalBounds;
    settings.setWindowBounds(
        new WindowBounds(bounds.x, bounds.y, bounds.width, bounds.height, maximized));
    settings.store();
  }
}
