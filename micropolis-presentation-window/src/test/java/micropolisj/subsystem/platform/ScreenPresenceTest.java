package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The events have no payload here, because without a display none can be made. */
class ScreenPresenceTest {
  private final List<String> told = new ArrayList<>();
  private final ScreenPresence presence =
      new ScreenPresence(
          active -> told.add("session " + active), awake -> told.add("screen " + awake));

  @Test
  void tellsThatTheSessionIsAway() {
    presence.userSessionDeactivated(null);

    assertThat(told).containsExactly("session false");
  }

  @Test
  void tellsThatTheSessionIsBack() {
    presence.userSessionActivated(null);

    assertThat(told).containsExactly("session true");
  }

  @Test
  void tellsThatTheScreenGoesOff() {
    presence.screenAboutToSleep(null);

    assertThat(told).containsExactly("screen false");
  }

  @Test
  void tellsThatTheScreenIsOnAgain() {
    presence.screenAwoke(null);

    assertThat(told).containsExactly("screen true");
  }
}
