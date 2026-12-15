package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Disasters the player starts. */
class DisasterActionsTest {
  private final GameFixture game = new GameFixture();

  @Test
  void aMeltdownWithoutNuclearPlantIsExplained() {
    game.getDestruction().setDisasterConfirmed(true);
    game.getActions().invoke(Disaster.MELTDOWN);

    assertThat(game.getMessages()).containsExactly(MicropolisMessage.NO_NUCLEAR_PLANTS);
  }

  @Test
  void anAirCrashWithoutAirplaneIsExplained() {
    game.getDestruction().setDisasterConfirmed(true);
    game.getActions().invoke(Disaster.AIR_CRASH);

    assertThat(game.getMessages()).containsExactly(MicropolisMessage.NO_AIRPLANE);
  }

  @ParameterizedTest
  @EnumSource(names = {"FIRE", "FLOOD", "MONSTER", "TORNADO", "EARTHQUAKE"})
  void aConfirmedDisasterNeedsSaving(Disaster disaster) {
    game.getDestruction().setDisasterConfirmed(true);
    game.getActions().invoke(disaster);

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void asksBeforeADisasterStarts() {
    game.getActions().invoke(Disaster.FIRE);

    assertThat(game.getDestruction().getShown()).containsExactly("FIRE?");
  }

  @Test
  void aDeclinedDisasterChangesNothing() {
    game.getActions().invoke(Disaster.MELTDOWN);

    assertThat(game.getMessages()).isEmpty();
  }

  @Test
  void aDeclinedDisasterNeedsNoSaving() {
    game.getActions().invoke(Disaster.FIRE);

    assertThat(game.getChanges().isDirty()).isFalse();
  }

  @Test
  void theSimulationContinuesAfterTheQuestion() {
    game.getSimulation().start();
    game.getActions().invoke(Disaster.FIRE);

    assertThat(game.getSimulation().isRunning()).isTrue();
  }
}
