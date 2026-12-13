package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.Disaster;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.render.InterpolationMode;
import org.junit.jupiter.api.Test;

@SuppressWarnings("PMD.TooManyMethods") // one method per behavior
class GameActionsTest {
  private final GameFixture game = new GameFixture();

  @Test
  void togglingAnOptionOfTheCityNeedsSaving() {
    game.getActions().toggleDisasters();

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void togglingSoundIsStored() {
    boolean before = game.getSettings().getOptions().sound();
    game.getPreferences().toggleSound();

    assertThat(game.getSettings().getOptions().sound()).isNotEqualTo(before);
  }

  @Test
  void smoothScalingChangesTheMap() {
    game.getPreferences().setSmoothScaling(true);

    assertThat(game.getMap().getInterpolationMode()).isEqualTo(InterpolationMode.BILINEAR);
  }

  @Test
  void theChosenDifficultyIsPreselectedNextTime() {
    game.getActions().setDifficulty(2);

    assertThat(game.getSettings().getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void choosingASpeedStartsAHaltedSimulation() {
    game.getActions().setSpeed(Speed.FAST);

    assertThat(game.getSimulation().isRunning()).isTrue();
  }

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

  @Test
  void lookingAtTheBudgetNeedsSaving() {
    game.getActions().viewBudget(() -> {});

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void theSettingsShowTheDifficultyOfTheCity() {
    game.getCity().getSettings().setGameLevel(2);

    assertThat(game.getPreferences().currentOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void appliedSettingsZoomTheMap() {
    game.getPreferences()
        .apply(game.getPreferences().currentOptions().withDifficultyAndZoom(0, 32));

    assertThat(game.getMap().getTileWidth()).isEqualTo(32);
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
