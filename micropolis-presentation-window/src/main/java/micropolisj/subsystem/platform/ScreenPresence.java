package micropolisj.subsystem.platform;

import java.awt.Desktop;
import java.awt.EventQueue;
import java.awt.desktop.ScreenSleepEvent;
import java.awt.desktop.ScreenSleepListener;
import java.awt.desktop.UserSessionEvent;
import java.awt.desktop.UserSessionListener;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * Tells when the player cannot see the screen although the window of the game keeps the focus. The
 * JDK reports the session on Windows (locked, or another user's) and macOS (another user's), the
 * display on macOS only and neither on Linux, where {@code LinuxScreenLock} asks logind about the
 * lock. A locked screen on macOS takes the focus instead.
 */
@RequiredArgsConstructor
public final class ScreenPresence implements UserSessionListener, ScreenSleepListener {

  /** Gets whether the session of the player is the one in use. */
  private final Consumer<Boolean> sessionActive;

  /** Gets whether the display is on. */
  private final Consumer<Boolean> screenAwake;

  /**
   * Listens to what the system reports, which is then told on the event thread.
   *
   * @param background a thread of its own, which following the lock on Linux keeps busy
   */
  public void listen(Executor background) {
    if (Desktop.isDesktopSupported()) {
      Desktop.getDesktop().addAppEventListener(this);
    }
    if (System.getProperty("os.name").startsWith("Linux")) {
      background.execute(
          new LinuxScreenLock(
              new SystemCommandLines(),
              new SystemCommand(),
              active -> EventQueue.invokeLater(() -> sessionActive.accept(active))));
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
