package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UnsavedChangesTest {
  private final UnsavedChanges changes = new UnsavedChanges();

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
  void aSimulationStepNeedsSavingAtOnce() {
    changes.simulationStepped();

    assertThat(changes.needsSaving()).isTrue();
  }

  @Test
  void savingSettlesAllChanges() {
    changes.playerActed();
    changes.saved();

    assertThat(changes.needsSaving()).isFalse();
  }
}
