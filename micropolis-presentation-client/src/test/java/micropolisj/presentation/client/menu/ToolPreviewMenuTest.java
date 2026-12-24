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

/** The switch of the preview, which only a modern city has. */
class ToolPreviewMenuTest {
  @TempDir private Path autosaves;

  private static List<MenuCommand> switchIn(MainMenuFixture game, GameMode mode) {
    game.getCity().getSettings().setMode(mode);
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults().withToolPreview(true),
            InterpolationMode.BILINEAR);
    String label = GuiStrings.STRINGS.getString("menu.options.tool_preview");
    return game.group("menu.options").entries().stream()
        .filter(MenuCommand.class::isInstance)
        .map(MenuCommand.class::cast)
        .filter(command -> command.label().equals(label))
        .toList();
  }

  @Test
  void isMissingInAClassicCity() {
    assertThat(switchIn(new MainMenuFixture(autosaves), GameMode.CLASSIC)).isEmpty();
  }

  @Test
  void isTickedInAModernCityWhileThePreviewIsOn() {
    assertThat(switchIn(new MainMenuFixture(autosaves), GameMode.MODERN))
        .singleElement()
        .returns(true, MenuCommand::selected);
  }

  @Test
  void switchesThePreview() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    boolean before = game.getSettings().getOptions().toolPreview();

    switchIn(game, GameMode.MODERN).forEach(command -> command.action().run());

    assertThat(game.getSettings().getOptions().toolPreview()).isNotEqualTo(before);
  }
}
