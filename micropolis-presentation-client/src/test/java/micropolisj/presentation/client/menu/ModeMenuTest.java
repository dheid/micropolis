package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModeMenuTest {
  private static final String CLASSIC = "menu.options.mode.classic";
  private static final String MODERN = "menu.options.mode.modern";
  private static final String RULE = "rule." + CityRule.DECAYING_POWER_CROSSINGS.name();

  @TempDir private Path autosaves;

  @Test
  void ticksTheModeOfTheCity() {
    assertThat(command(new MainMenuFixture(autosaves), CLASSIC).selected()).isTrue();
  }

  @Test
  void disablesTheRulesOfAClassicCity() {
    assertThat(command(new MainMenuFixture(autosaves), RULE).enabled()).isFalse();
  }

  @Test
  void switchesTheCityToTheModernMode() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    command(game, MODERN).action().run();
    shown(game);

    assertThat(command(game, MODERN).selected()).isTrue();
  }

  @Test
  void ticksTheRulesOfAModernCity() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    command(game, MODERN).action().run();
    shown(game);

    assertThat(command(game, RULE))
        .extracting(MenuCommand::enabled, MenuCommand::selected)
        .containsExactly(true, true);
  }

  @Test
  void givesTheRulesNoShortcut() {
    assertThat(command(new MainMenuFixture(autosaves), RULE).shortcut()).isNull();
  }

  private static void shown(MainMenuFixture game) {
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults(),
            InterpolationMode.BILINEAR);
  }

  private static MenuCommand command(MainMenuFixture game, String key) {
    String mode = GuiStrings.STRINGS.getString("menu.options.mode");
    String label = GuiStrings.STRINGS.getString(key);
    return game.group("menu.options").entries().stream()
        .filter(MenuGroup.class::isInstance)
        .map(MenuGroup.class::cast)
        .filter(group -> group.label().equals(mode))
        .flatMap(group -> group.entries().stream())
        .filter(MenuCommand.class::isInstance)
        .map(MenuCommand.class::cast)
        .filter(command -> command.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError(key));
  }
}
