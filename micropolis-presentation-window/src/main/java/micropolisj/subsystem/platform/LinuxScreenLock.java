package micropolisj.subsystem.platform;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;

/**
 * Follows the lock of the screen on Linux, where the JDK reports none. The desktop (GNOME, KDE)
 * tells the login manager logind, whose signals arrive without asking again and again. A signal
 * only says that something changed; the state of the own session is then read from logind.
 */
@RequiredArgsConstructor
final class LinuxScreenLock implements Runnable {
  private static final List<String> SIGNALS =
      List.of("gdbus", "monitor", "--system", "--dest", "org.freedesktop.login1");
  private static final List<String> LOCKED_HINT =
      List.of(
          "busctl",
          "--auto-start=no",
          "get-property",
          "org.freedesktop.login1",
          "/org/freedesktop/login1/session/auto",
          "org.freedesktop.login1.Session",
          "LockedHint");

  /** Runs a program and gets its lines as they come. */
  private final Function<List<String>, Stream<String>> signals;

  private final Function<List<String>, String> commands;

  /** Gets whether the session of the player can be used, so not locked. */
  private final Consumer<Boolean> sessionActive;

  /** Follows the lock until the signals end, so run it on a thread of its own. */
  @Override
  public void run() {
    try (Stream<String> lines = signals.apply(SIGNALS)) {
      lines
          .filter(line -> line.contains("LockedHint"))
          .forEach(line -> sessionActive.accept(!isLocked()));
    }
    // without signals an unlock would go unnoticed
    sessionActive.accept(true);
  }

  private boolean isLocked() {
    return commands.apply(LOCKED_HINT).startsWith("b true");
  }
}
