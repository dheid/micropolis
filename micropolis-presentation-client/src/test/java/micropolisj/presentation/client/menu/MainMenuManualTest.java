package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.keys.Shortcut;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The entry of the Help menu that opens the manual. */
class MainMenuManualTest {
  private static final String HELP = "menu.help";
  private static final String MANUAL = "menu.help.manual";

  @TempDir private Path autosaves;

  @Test
  void opensTheManualWithF1() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    assertThat(game.command(HELP, MANUAL).shortcut()).isEqualTo(Shortcut.withoutModifiers("F1"));
  }

  @Test
  void opensTheManualFromTheHelpMenu() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command(HELP, MANUAL).action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("manual");
  }

  @Test
  void startsTheTutorialFromTheHelpMenu() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command(HELP, "menu.help.tutorial").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("tutorial");
  }

  @Test
  void checksForUpdatesFromTheHelpMenu() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command(HELP, "menu.help.updates").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("updates");
  }
}
