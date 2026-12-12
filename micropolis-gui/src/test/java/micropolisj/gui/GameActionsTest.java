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
    game.actions.toggleDisasters();

    assertThat(game.changes.needsSaving()).isTrue();
  }

  @Test
  void togglingSoundIsStored() {
    boolean before = game.settings.options().sound();
    game.preferences.toggleSound();

    assertThat(game.settings.options().sound()).isNotEqualTo(before);
  }

  @Test
  void smoothScalingChangesTheMap() {
    game.preferences.setSmoothScaling(true);

    assertThat(game.map.getInterpolationMode()).isEqualTo(InterpolationMode.BILINEAR);
  }

  @Test
  void theChosenDifficultyIsPreselectedNextTime() {
    game.actions.setDifficulty(2);

    assertThat(game.settings.options().difficulty()).isEqualTo(2);
  }

  @Test
  void choosingASpeedStartsAHaltedSimulation() {
    game.actions.setSpeed(Speed.FAST);

    assertThat(game.simulation.isRunning()).isTrue();
  }

  @Test
  void aMeltdownWithoutNuclearPlantIsExplained() {
    game.destruction.disasterConfirmed = true;
    game.actions.invoke(Disaster.MELTDOWN);

    assertThat(game.messages).containsExactly(MicropolisMessage.NO_NUCLEAR_PLANTS);
  }

  @Test
  void lookingAtTheBudgetNeedsSaving() {
    game.actions.viewBudget(() -> {});

    assertThat(game.changes.needsSaving()).isTrue();
  }

  @Test
  void theSettingsShowTheDifficultyOfTheCity() {
    game.city.setGameLevel(2);

    assertThat(game.preferences.currentOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void appliedSettingsZoomTheMap() {
    game.preferences.apply(game.preferences.currentOptions().withDifficultyAndZoom(0, 32));

    assertThat(game.map.getTileWidth()).isEqualTo(32);
  }

  @Test
  void asksBeforeADisasterStarts() {
    game.actions.invoke(Disaster.FIRE);

    assertThat(game.destruction.shown).containsExactly("FIRE?");
  }

  @Test
  void aDeclinedDisasterChangesNothing() {
    game.actions.invoke(Disaster.MELTDOWN);

    assertThat(game.messages).isEmpty();
  }

  @Test
  void aDeclinedDisasterNeedsNoSaving() {
    game.actions.invoke(Disaster.FIRE);

    assertThat(game.changes.needsSaving()).isFalse();
  }

  @Test
  void theSimulationContinuesAfterTheQuestion() {
    game.simulation.start();
    game.actions.invoke(Disaster.FIRE);

    assertThat(game.simulation.isRunning()).isTrue();
  }
}
