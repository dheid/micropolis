package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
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
          new FakeDestructionPrompts(),
          move -> {});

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
    actions
        .getModes()
        .applyRules(EnumSet.complementOf(EnumSet.of(CityRule.DECAYING_POWER_CROSSINGS)));

    actions.getModes().chooseMode(GameMode.MODERN);

    assertThat(city.getSettings().has(CityRule.DECAYING_POWER_CROSSINGS)).isFalse();
  }

  @Test
  void appliedRulesReplaceTheRulesOfTheCity() {
    actions.getModes().chooseMode(GameMode.MODERN);

    actions.getModes().applyRules(EnumSet.of(CityRule.RAIL_NOISE));

    assertThat(city.getSettings().getOptions().rules()).containsExactly(CityRule.RAIL_NOISE);
  }

  @Test
  void applyingOtherRulesNeedsSaving() {
    actions.getModes().chooseMode(GameMode.MODERN);
    changes.saved();

    actions.getModes().applyRules(EnumSet.of(CityRule.RAIL_NOISE));

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void applyingTheRulesTheCityHasNeedsNoSaving() {
    actions.getModes().chooseMode(GameMode.MODERN);
    changes.saved();

    actions.getModes().applyRules(city.getSettings().getOptions().rules());

    assertThat(changes.isDirty()).isFalse();
  }
}
