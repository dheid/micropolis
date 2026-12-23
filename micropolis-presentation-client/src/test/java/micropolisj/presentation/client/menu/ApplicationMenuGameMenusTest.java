package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The menus of the game beside the application menu of macOS. */
class ApplicationMenuGameMenusTest {
  private static final String SAVE = "Save";
  private static final String QUIT = "Quit";
  private static final String SEPARATOR = "-";

  @TempDir private Path autosaves;

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  private static MenuCommand command(String label, MenuRole role) {
    return new MenuCommand(
        label,
        null,
        null,
        CommandKind.PLAIN,
        role,
        /* selected= */ false,
        /* enabled= */ true,
        () -> {});
  }

  private static List<String> labels(List<MenuEntry> entries) {
    return entries.stream()
        .map(entry ->
            switch (entry) {
              case MenuCommand command -> command.label();
              case MenuGroup group -> group.label();
              default -> SEPARATOR;
            })
        .toList();
  }

  private MainMenuFixture fixture() {
    return new MainMenuFixture(autosaves);
  }

  @Test
  void keepTheHelpMenuWithTheManualBesideAbout() {
    assertThat(ApplicationMenu.gameMenus(fixture().getMenu().menus()))
        .extracting(MenuGroup::label)
        .containsExactly(
            text("menu.game"),
            text("menu.view"),
            text("menu.options"),
            text("menu.disasters"),
            text("menu.help"));
  }

  @Test
  void keepTheHelpMenuWithTheSecrets() {
    MainMenuFixture game = fixture();
    game.getState().showSecrets(true);

    assertThat(ApplicationMenu.gameMenus(game.getMenu().menus()).getLast().entries())
        .extracting(MenuCommand.class::cast)
        .extracting(MenuCommand::label)
        .containsExactly(
            text("menu.help.manual"),
            text("menu.help.tutorial"),
            text("menu.help.updates"),
            text("menu.help.report"),
            text("menu.help.secrets"));
  }

  @Test
  void leaveOutQuitAndSettings() {
    List<MenuGroup> menus = ApplicationMenu.gameMenus(fixture().getMenu().menus());

    assertThat(menus.stream().flatMap(group -> labels(group.entries()).stream()))
        .doesNotContain(text("menu.game.quit"), text("menu.game.settings"));
  }

  @Test
  void dropSeparatorsThatNoLongerSeparate() {
    List<MenuEntry> entries =
        List.of(
            new MenuSeparator(),
            command("About", MenuRole.ABOUT),
            new MenuSeparator(),
            command(SAVE, MenuRole.ORDINARY),
            new MenuSeparator(),
            command("Settings", MenuRole.SETTINGS),
            new MenuSeparator(),
            command("Zoom", MenuRole.ORDINARY),
            new MenuSeparator(),
            command(QUIT, MenuRole.QUIT));

    assertThat(
            labels(
                ApplicationMenu.gameMenus(List.of(new MenuGroup("Game", 'G', entries)))
                    .getFirst()
                    .entries()))
        .containsExactly(SAVE, SEPARATOR, "Zoom");
  }

  @Test
  void leaveOutTheCommandsOfSubmenus() {
    MenuGroup more = new MenuGroup("More", null, List.of(command(QUIT, MenuRole.QUIT)));
    List<MenuGroup> menus =
        List.of(new MenuGroup("Game", 'G', List.of(command(SAVE, MenuRole.ORDINARY), more)));

    assertThat(labels(ApplicationMenu.gameMenus(menus).getFirst().entries())).containsExactly(SAVE);
  }
}
