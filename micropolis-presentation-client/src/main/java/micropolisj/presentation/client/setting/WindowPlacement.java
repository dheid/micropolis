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
  /** The size the window returns to from maximized on the first start, before it is resized. */
  private static final int FIRST_WIDTH = 1280;

  private static final int FIRST_HEIGHT = 800;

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

  /**
   * Where the window opens: where it was in the previous session, or on the first start and when
   * that place can no longer be seen (a disconnected monitor), in the middle of the first screen at
   * most {@value #FIRST_WIDTH} x {@value #FIRST_HEIGHT} large.
   */
  public ScreenArea opening() {
    return restorable()
        .map(bounds -> new ScreenArea(bounds.x(), bounds.y(), bounds.width(), bounds.height()))
        .orElseGet(this::centered);
  }

  /** Whether the window opens maximized: as before, and on the first start. */
  public boolean opensMaximized() {
    return restorable().map(WindowBounds::maximized).orElse(true);
  }

  private ScreenArea centered() {
    List<ScreenArea> all = screens.get();
    if (all.isEmpty()) {
      return new ScreenArea(0, 0, FIRST_WIDTH, FIRST_HEIGHT);
    }
    ScreenArea screen = all.getFirst();
    int width = Math.min(FIRST_WIDTH, screen.width());
    int height = Math.min(FIRST_HEIGHT, screen.height());
    return new ScreenArea(
        screen.x() + (screen.width() - width) / 2,
        screen.y() + (screen.height() - height) / 2,
        width,
        height);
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
