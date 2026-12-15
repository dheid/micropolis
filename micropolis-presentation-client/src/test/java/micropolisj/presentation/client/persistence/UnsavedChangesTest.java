package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UnsavedChangesTest {
  private final UnsavedChanges changes = new UnsavedChanges();

  @Test
  void aFreshCityNeedsNoSaving() {
    assertThat(changes.isDirty()).isFalse();
  }

  @Test
  void anActionOfThePlayerNeedsSavingAtOnce() {
    changes.playerActed();

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void aSimulationStepNeedsSavingAtOnce() {
    changes.simulationStepped();

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void savingSettlesAllChanges() {
    changes.playerActed();
    changes.saved();

    assertThat(changes.isDirty()).isFalse();
  }
}
