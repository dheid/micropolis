package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModeMenuTest {
  private static final String CLASSIC = "menu.options.mode.classic";
  private static final String MODERN = "menu.options.mode.modern";
  private static final String RULES = "menu.options.mode.rules";

  @TempDir private Path autosaves;

  @Test
  void ticksTheModeOfTheCity() {
    assertThat(command(new MainMenuFixture(autosaves), CLASSIC).selected()).isTrue();
  }

  @Test
  void switchesTheCityToTheModernMode() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    command(game, MODERN).action().run();
    shown(game);

    assertThat(command(game, MODERN).selected()).isTrue();
  }

  @Test
  void listsTheModesAndTheRulesDialogOnly() {
    assertThat(entriesOfTheModeMenu(new MainMenuFixture(autosaves)))
        .filteredOn(MenuCommand.class::isInstance)
        .hasSize(3);
  }

  @Test
  void disablesTheRulesOfAClassicCity() {
    assertThat(command(new MainMenuFixture(autosaves), RULES).enabled()).isFalse();
  }

  @Test
  void enablesTheRulesOfAModernCity() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    command(game, MODERN).action().run();
    shown(game);

    assertThat(command(game, RULES).enabled()).isTrue();
  }

  @Test
  void opensTheRulesDialog() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    command(game, MODERN).action().run();
    shown(game);

    command(game, RULES).action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("rules");
  }

  @Test
  void givesTheRulesDialogAShortcut() {
    assertThat(command(new MainMenuFixture(autosaves), RULES).shortcut()).isNotNull();
  }

  private static void shown(MainMenuFixture game) {
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults(),
            InterpolationMode.BILINEAR);
  }

  private static List<MenuEntry> entriesOfTheModeMenu(MainMenuFixture game) {
    String mode = GuiStrings.STRINGS.getString("menu.options.mode");
    return game.group("menu.options").entries().stream()
        .filter(MenuGroup.class::isInstance)
        .map(MenuGroup.class::cast)
        .filter(group -> group.label().equals(mode))
        .flatMap(group -> group.entries().stream())
        .toList();
  }

  private static MenuCommand command(MainMenuFixture game, String key) {
    String label = GuiStrings.STRINGS.getString(key);
    return entriesOfTheModeMenu(game).stream()
        .filter(MenuCommand.class::isInstance)
        .map(MenuCommand.class::cast)
        .filter(command -> command.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError(key));
  }
}
