package micropolisj.presentation.client.setting;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** Remembers where the main window was, across sessions. */
@RequiredArgsConstructor
public final class WindowPlacement {
  private final UserSettings settings;
  // supplies the usable area of every screen
  private final Supplier<List<ScreenArea>> screens;

  // bounds of the window while it is not maximized; restored when the window is maximized
  /** The bounds to return to from a maximized window. */
  @Setter(AccessLevel.PUBLIC)
  private @Nullable ScreenArea normalBounds;

  /** The placement of the previous session, if it can still be seen. */
  public Optional<WindowBounds> restorable() {
    return Optional.ofNullable(settings.getWindowBounds())
        .filter(bounds -> WindowScreens.isVisibleOnAny(bounds, screens.get()));
  }

  /** Follows the bounds of the window, so that a maximized one knows where to return to. */
  public void track(ScreenArea bounds, boolean maximized) {
    // On some window managers (e.g. X11) the resize event for maximizing arrives before the
    // window state changes, so the flag alone would record the maximized size as "normal".
    if (!maximized && !WindowScreens.coversAny(bounds, screens.get())) {
      normalBounds = bounds;
    }
  }

  /** Stores the placement for the next session. */
  public void persist(ScreenArea current, boolean maximized) {
    ScreenArea bounds = !maximized || normalBounds == null ? current : normalBounds;
    settings.setWindowBounds(
        new WindowBounds(bounds.x(), bounds.y(), bounds.width(), bounds.height(), maximized));
    settings.store();
  }
}
