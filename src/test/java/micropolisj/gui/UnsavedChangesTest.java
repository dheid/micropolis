package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class UnsavedChangesTest {
  private final MutableClock clock = new MutableClock();
  private final UnsavedChanges changes = new UnsavedChanges(clock);

  @Test
  void aFreshCityNeedsNoSaving() {
    assertThat(changes.needsSaving()).isFalse();
  }

  @Test
  void anActionOfThePlayerNeedsSavingAtOnce() {
    changes.playerActed();

    assertThat(changes.needsSaving()).isTrue();
  }

  @Test
  void anUntouchedSimulationNeedsNoSavingWithinHalfAMinute() {
    changes.simulationStepped();
    clock.advance(Duration.ofSeconds(30));

    assertThat(changes.needsSaving()).isFalse();
  }

  @Test
  void anUntouchedSimulationNeedsSavingAfterHalfAMinute() {
    changes.simulationStepped();
    clock.advance(Duration.ofSeconds(31));

    assertThat(changes.needsSaving()).isTrue();
  }

  @Test
  void timeAloneNeedsNoSaving() {
    clock.advance(Duration.ofHours(1));

    assertThat(changes.needsSaving()).isFalse();
  }

  @Test
  void savingSettlesAllChanges() {
    changes.playerActed();
    changes.saved();

    assertThat(changes.needsSaving()).isFalse();
  }
}
