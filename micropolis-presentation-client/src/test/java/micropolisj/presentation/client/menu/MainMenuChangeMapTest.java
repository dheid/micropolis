package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.keys.Shortcut;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The map of how the land value changed is offered in the modern mode only. */
class MainMenuChangeMapTest {
  private static final String CHANGE = "menu.overlays.LANDVALUE_CHANGE_OVERLAY";
  private static final String CRIME_CHANGE = "menu.overlays.CRIME_CHANGE_OVERLAY";
  private static final String POLLUTION_CHANGE = "menu.overlays.POLLUTION_CHANGE_OVERLAY";

  @TempDir private Path autosaves;

  private List<MenuCommand> overlaysOf(GameMode mode) {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions().withMode(mode),
            GameOptions.defaults(),
            InterpolationMode.NEAREST_NEIGHBOR);
    String overlays = STRINGS.getString("menu.overlays");
    return game.group("menu.view").entries().stream()
        .filter(MenuGroup.class::isInstance)
        .map(MenuGroup.class::cast)
        .filter(group -> group.label().equals(overlays))
        .flatMap(group -> group.entries().stream())
        .map(MenuCommand.class::cast)
        .toList();
  }

  @Test
  void isAbsentInTheClassicMode() {
    assertThat(overlaysOf(GameMode.CLASSIC))
        .extracting(MenuCommand::label)
        .doesNotContain(STRINGS.getString(CHANGE));
  }

  @Test
  void standsBelowTheLandValueInTheModernMode() {
    assertThat(overlaysOf(GameMode.MODERN))
        .extracting(MenuCommand::label)
        .containsSubsequence(
            STRINGS.getString("menu.overlays.LANDVALUE_OVERLAY"),
            STRINGS.getString(CHANGE),
            STRINGS.getString("menu.overlays.CRIME_OVERLAY"));
  }

  @Test
  void crimeAndPollutionChangesAreAbsentInTheClassicMode() {
    assertThat(overlaysOf(GameMode.CLASSIC))
        .extracting(MenuCommand::label)
        .doesNotContain(STRINGS.getString(CRIME_CHANGE), STRINGS.getString(POLLUTION_CHANGE));
  }

  @Test
  void crimeAndPollutionChangesStandBelowTheirOverlaysInTheModernMode() {
    assertThat(overlaysOf(GameMode.MODERN))
        .extracting(MenuCommand::label)
        .containsSubsequence(
            STRINGS.getString("menu.overlays.CRIME_OVERLAY"),
            STRINGS.getString(CRIME_CHANGE),
            STRINGS.getString("menu.overlays.POLLUTE_OVERLAY"),
            STRINGS.getString(POLLUTION_CHANGE));
  }

  @Test
  void crimeAndPollutionChangesAreReachedByTheirShortcuts() {
    assertThat(overlaysOf(GameMode.MODERN))
        .filteredOn(command ->
            command.label().equals(STRINGS.getString(CRIME_CHANGE))
                || command.label().equals(STRINGS.getString(POLLUTION_CHANGE)))
        .extracting(MenuCommand::shortcut)
        .containsExactly(Shortcut.parse("alt shift I"), Shortcut.parse("alt shift P"));
  }

  @Test
  void isReachedByItsShortcut() {
    assertThat(overlaysOf(GameMode.MODERN))
        .filteredOn(command -> command.label().equals(STRINGS.getString(CHANGE)))
        .extracting(MenuCommand::shortcut)
        .containsExactly(Shortcut.parse("alt shift V"));
  }
}
