package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.UserSettings;
import org.junit.jupiter.api.Test;

class GameActionsTest {
  private final City city = new City(new Random(1));
  private final UnsavedChanges changes = new UnsavedChanges();
  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final GameActions actions =
      new GameActions(
          city::getSettings,
          city::getDisasters,
          changes,
          new RecordingSimulation(),
          settings,
          message -> {},
          new FakeDestructionPrompts(),
          move -> {});

  @Test
  void togglingAnOptionOfTheCityNeedsSaving() {
    actions.toggleDisasters();

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void togglingTheAutoBudgetChangesTheCity() {
    boolean before = city.getSettings().getOptions().autoBudget();
    actions.toggleAutoBudget();

    assertThat(city.getSettings().getOptions().autoBudget()).isNotEqualTo(before);
  }

  @Test
  void togglingTheAutoBulldozerChangesTheCity() {
    boolean before = city.getSettings().getOptions().autoBulldoze();
    actions.toggleAutoBulldoze();

    assertThat(city.getSettings().getOptions().autoBulldoze()).isNotEqualTo(before);
  }

  @Test
  void togglingTheAutoGoChangesTheCity() {
    boolean before = city.getSettings().getOptions().autoGo();
    actions.toggleAutoGo();

    assertThat(city.getSettings().getOptions().autoGo()).isNotEqualTo(before);
  }

  @Test
  void togglingDisastersChangesTheCity() {
    boolean before = city.getSettings().getOptions().noDisasters();
    actions.toggleDisasters();

    assertThat(city.getSettings().getOptions().noDisasters()).isNotEqualTo(before);
  }

  @Test
  void chosenDifficultyChangesTheCity() {
    actions.setDifficulty(2);

    assertThat(city.getSettings().getOptions().gameLevel()).isEqualTo(2);
  }

  @Test
  void chosenDifficultyIsRememberedForNextTime() {
    actions.setDifficulty(2);

    assertThat(settings.getOptions().difficulty()).isEqualTo(2);
  }

  @Test
  void lookingAtTheBudgetNeedsSaving() {
    actions.viewBudget(() -> {});

    assertThat(changes.isDirty()).isTrue();
  }

  @Test
  void lookingAtTheBudgetShowsIt() {
    List<String> shown = new ArrayList<>();
    actions.viewBudget(() -> shown.add("budget"));

    assertThat(shown).containsExactly("budget");
  }
}
