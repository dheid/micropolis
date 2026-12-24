package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The entry of the goals, which only a modern city has. */
class GoalsMenuTest {
  @TempDir private Path autosaves;

  private MainMenuFixture gameIn(GameMode mode) {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getCity().getSettings().setMode(mode);
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults(),
            InterpolationMode.BILINEAR);
    return game;
  }

  private static List<MenuCommand> goals(MainMenuFixture game) {
    String label = GuiStrings.STRINGS.getString("menu.options.goals");
    return game.group("menu.options").entries().stream()
        .filter(MenuCommand.class::isInstance)
        .map(MenuCommand.class::cast)
        .filter(command -> command.label().equals(label))
        .toList();
  }

  @Test
  void isMissingInAClassicCity() {
    assertThat(goals(gameIn(GameMode.CLASSIC))).isEmpty();
  }

  @Test
  void hasAShortcutInAModernCity() {
    assertThat(goals(gameIn(GameMode.MODERN)))
        .singleElement()
        .extracting(MenuCommand::shortcut)
        .isNotNull();
  }

  @Test
  void opensTheGoals() {
    MainMenuFixture game = gameIn(GameMode.MODERN);
    goals(game).forEach(command -> command.action().run());

    assertThat(game.getWindows().getOpened()).containsExactly("goals");
  }
}
