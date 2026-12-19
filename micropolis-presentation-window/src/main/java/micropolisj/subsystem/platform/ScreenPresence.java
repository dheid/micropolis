package micropolisj.subsystem.platform;

import java.awt.Desktop;
import java.awt.desktop.ScreenSleepEvent;
import java.awt.desktop.ScreenSleepListener;
import java.awt.desktop.UserSessionEvent;
import java.awt.desktop.UserSessionListener;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Tells when the player cannot see the screen although the window of the game keeps the focus. The
 * JDK reports the session on Windows (locked, or another user's) and macOS (another user's), the
 * display on macOS only and neither on Linux. A locked screen on macOS takes the focus instead.
 */
@RequiredArgsConstructor
public final class ScreenPresence implements UserSessionListener, ScreenSleepListener {

  /** Gets whether the session of the player is the one in use. */
  private final Consumer<Boolean> sessionActive;

  /** Gets whether the display is on. */
  private final Consumer<Boolean> screenAwake;

  /** Listens to what the desktop reports, which it then does on the event thread. */
  public void listen() {
    if (Desktop.isDesktopSupported()) {
      Desktop.getDesktop().addAppEventListener(this);
    }
  }

  @Override
  public void userSessionDeactivated(@Nullable UserSessionEvent event) {
    sessionActive.accept(false);
  }

  @Override
  public void userSessionActivated(@Nullable UserSessionEvent event) {
    sessionActive.accept(true);
  }

  @Override
  public void screenAboutToSleep(@Nullable ScreenSleepEvent event) {
    screenAwake.accept(false);
  }

  @Override
  public void screenAwoke(@Nullable ScreenSleepEvent event) {
    screenAwake.accept(true);
  }
}
