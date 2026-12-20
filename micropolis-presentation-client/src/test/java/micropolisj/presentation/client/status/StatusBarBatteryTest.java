package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** The note of the status bar that tells why the picture moves less smoothly. */
class StatusBarBatteryTest {
  private final StatusBarModel status = new StatusBarModel();

  @Test
  void showsNoNoteAtFirst() {
    assertThat(status.isBatterySaving()).isFalse();
  }

  @Test
  void showsTheNoteWhileTheGameSavesBattery() {
    status.showBatterySaving(true);

    assertThat(status.isBatterySaving()).isTrue();
  }

  @Test
  void takesTheNoteAwayWhenSavingEnds() {
    status.showBatterySaving(true);
    status.showBatterySaving(false);

    assertThat(status.isBatterySaving()).isFalse();
  }

  @Test
  void tellsSubscribersOfAChange() {
    AtomicInteger changes = new AtomicInteger();
    status.subscribe(changes::incrementAndGet);
    status.showBatterySaving(true);

    assertThat(changes).hasValue(1);
  }

  @Test
  void tellsNobodyWhenNothingChanges() {
    AtomicInteger changes = new AtomicInteger();
    status.subscribe(changes::incrementAndGet);
    status.showBatterySaving(false);

    assertThat(changes).hasValue(0);
  }
}
