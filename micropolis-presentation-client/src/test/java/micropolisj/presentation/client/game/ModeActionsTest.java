package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class ModeActionsTest {
  private final City city = new City(new Random(1));
  private final UnsavedChanges changes = new UnsavedChanges();
  private final GameActions actions =
      new GameActions(
          city::getSettings,
          city::getDisasters,
          changes,
          new RecordingSimulation(),
          new UserSettings(new FakePreferenceStore()),
          message -> {},
          new FakeDestructionPrompts());

  @Test
  void choosingAModeChangesTheCity() {
    actions.getModes().chooseMode(GameMode.MODERN);

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void choosingAModeNeedsSaving() {
    actions.getModes().chooseMode(GameMode.MODERN);

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void choosingTheShownModeAgainKeepsSwitchedOffRules() {
    actions.getModes().chooseMode(GameMode.MODERN);
    actions.getModes().toggleRule(CityRule.DECAYING_POWER_CROSSINGS);

    actions.getModes().chooseMode(GameMode.MODERN);

    assertThat(city.getSettings().has(CityRule.DECAYING_POWER_CROSSINGS)).isFalse();
  }

  @Test
  void togglingARuleTwiceSwitchesItOnAgain() {
    actions.getModes().chooseMode(GameMode.MODERN);
    actions.getModes().toggleRule(CityRule.DECAYING_POWER_CROSSINGS);

    actions.getModes().toggleRule(CityRule.DECAYING_POWER_CROSSINGS);

    assertThat(city.getSettings().has(CityRule.DECAYING_POWER_CROSSINGS)).isTrue();
  }
}
