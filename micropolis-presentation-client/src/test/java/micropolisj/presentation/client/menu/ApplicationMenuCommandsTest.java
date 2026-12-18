package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The commands that the application menu of macOS runs. */
class ApplicationMenuCommandsTest {
  @TempDir private Path autosaves;

  private List<String> run(MenuRole role) {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    ApplicationMenu.commandFor(game.getMenu().menus(), role).orElseThrow().action().run();
    return game.getWindows().getOpened();
  }

  @Test
  void aboutShowsWhatTheProgramIs() {
    assertThat(run(MenuRole.ABOUT)).containsExactly("about");
  }

  @Test
  void settingsOpensTheSettings() {
    assertThat(run(MenuRole.SETTINGS)).containsExactly("settings");
  }

  @Test
  void quitEndsTheProgram() {
    assertThat(run(MenuRole.QUIT)).containsExactly("exit");
  }

  @Test
  void ignoresADisabledCommand() {
    MenuCommand about =
        new MenuCommand(
            "About",
            null,
            null,
            CommandKind.PLAIN,
            MenuRole.ABOUT,
            /* selected= */ false,
            /* enabled= */ false,
            () -> {});
    List<MenuGroup> menus =
        List.of(new MenuGroup("Help", null, List.of(new MenuGroup("More", null, List.of(about)))));

    assertThat(ApplicationMenu.commandFor(menus, MenuRole.ABOUT)).isEmpty();
  }

  @Test
  void findsACommandInASubmenu() {
    MenuCommand about =
        new MenuCommand(
            "About",
            null,
            null,
            CommandKind.PLAIN,
            MenuRole.ABOUT,
            /* selected= */ false,
            /* enabled= */ true,
            () -> {});
    List<MenuGroup> menus =
        List.of(new MenuGroup("Help", null, List.of(new MenuGroup("More", null, List.of(about)))));

    assertThat(ApplicationMenu.commandFor(menus, MenuRole.ABOUT)).contains(about);
  }
}
