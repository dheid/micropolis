package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.setting.AudioChannel;
import org.junit.jupiter.api.Test;

class GameActionsTest {
  private final GameFixture game = new GameFixture();

  @Test
  void togglingAnOptionOfTheCityNeedsSaving() {
    game.getActions().toggleDisasters();

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void togglingTheAutoBudgetChangesTheCity() {
    boolean before = game.city().getSettings().getOptions().autoBudget();
    game.getActions().toggleAutoBudget();

    assertThat(game.city().getSettings().getOptions().autoBudget()).isNotEqualTo(before);
  }

  @Test
  void togglingTheAutoBulldozerChangesTheCity() {
    boolean before = game.city().getSettings().getOptions().autoBulldoze();
    game.getActions().toggleAutoBulldoze();

    assertThat(game.city().getSettings().getOptions().autoBulldoze()).isNotEqualTo(before);
  }

  @Test
  void togglingSoundIsStored() {
    boolean before = game.getSettings().getOptions().sound();
    PreferencesFixture.preferencesOf(game).toggle(AudioChannel.SOUND);

    assertThat(game.getSettings().getOptions().sound()).isNotEqualTo(before);
  }

  @Test
  void smoothScalingChangesTheMap() {
    PreferencesFixture.preferencesOf(game).setSmoothScaling(true);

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
  void lookingAtTheBudgetNeedsSaving() {
    game.getActions().viewBudget(() -> {});

    assertThat(game.getChanges().isDirty()).isTrue();
  }

  @Test
  void theSettingsShowTheDifficultyOfTheCity() {
    game.city().getSettings().setGameLevel(2);

    assertThat(PreferencesFixture.preferencesOf(game).currentOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void appliedSettingsZoomTheMap() {
    PreferencesFixture.preferencesOf(game)
        .apply(
            PreferencesFixture.preferencesOf(game).currentOptions().withDifficultyAndZoom(0, 32));

    assertThat(game.getMap().getView().getTileSize()).isEqualTo(32);
  }
}
