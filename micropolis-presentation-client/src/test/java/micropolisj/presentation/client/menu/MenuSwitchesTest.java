package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.setting.DisplaySwitch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MenuSwitchesTest {
  private static final String OPTIONS = "menu.options";

  @TempDir private Path autosaves;

  private MainMenuFixture fixture() {
    return new MainMenuFixture(autosaves);
  }

  @Test
  void ticksTheSwitchesOfTheOriginalAtFirst() {
    assertThat(fixture().command(OPTIONS, "menu.options.animation").selected()).isTrue();
  }

  @Test
  void switchesTheNoticesOffFromTheMenu() {
    MainMenuFixture game = fixture();

    game.command(OPTIONS, "menu.options.notices").action().run();

    assertThat(game.getSettings().getOptions().switchedOff())
        .containsExactly(DisplaySwitch.NOTICES);
  }
}
