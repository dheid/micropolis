package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** The lines stand for what {@code gdbus monitor} prints about the signals of logind. */
class LinuxScreenLockTest {
  private static final String LOCK_HINT_CHANGED =
      "/org/freedesktop/login1/session/_32: org.freedesktop.DBus.Properties.PropertiesChanged "
          + "('org.freedesktop.login1.Session', {'LockedHint': <true>}, @as [])";

  private final List<Boolean> told = new ArrayList<>();
  private final List<List<String>> asked = new ArrayList<>();

  private void follow(String answer, String... lines) {
    new LinuxScreenLock(
            command -> {
              asked.add(command);
              return Stream.of(lines);
            },
            command -> {
              asked.add(command);
              return answer;
            },
            told::add)
        .run();
  }

  /** The last value is for the end of the signals, without which no unlock would arrive. */
  @Test
  void tellsALockAndLetsTheGameGoOnWhenTheSignalsEnd() {
    follow("b true\n", LOCK_HINT_CHANGED);

    assertThat(told).containsExactly(false, true);
  }

  @Test
  void tellsAnUnlock() {
    follow("b false\n", LOCK_HINT_CHANGED);

    assertThat(told).containsExactly(true, true);
  }

  @Test
  void leavesOtherSignalsOfTheLoginManagerAlone() {
    follow("b true\n", "Monitoring signals from all objects owned by org.freedesktop.login1");

    assertThat(told).containsExactly(true);
  }

  @Test
  void listensToTheLoginManagerAndAsksItForTheOwnSession() {
    follow("b true\n", LOCK_HINT_CHANGED);

    assertThat(asked)
        .containsExactly(
            List.of("gdbus", "monitor", "--system", "--dest", "org.freedesktop.login1"),
            List.of(
                "busctl",
                "--auto-start=no",
                "get-property",
                "org.freedesktop.login1",
                "/org/freedesktop/login1/session/auto",
                "org.freedesktop.login1.Session",
                "LockedHint"));
  }
}
