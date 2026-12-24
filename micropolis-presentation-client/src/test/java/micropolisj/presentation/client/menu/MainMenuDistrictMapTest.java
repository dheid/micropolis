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

/** The map of the districts is offered in the modern mode only. */
class MainMenuDistrictMapTest {
  private static final String DISTRICTS = "menu.overlays.DISTRICT_OVERLAY";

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
        .doesNotContain(STRINGS.getString(DISTRICTS));
  }

  @Test
  void isReachedByItsShortcutInTheModernMode() {
    assertThat(overlaysOf(GameMode.MODERN))
        .filteredOn(command -> command.label().equals(STRINGS.getString(DISTRICTS)))
        .extracting(MenuCommand::shortcut)
        .containsExactly(Shortcut.parse("alt shift D"));
  }
}
