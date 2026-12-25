package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MenuOrderTest {
  private static final String SEPARATOR = "|";

  @TempDir private Path autosaves;

  private static String text(String key) {
    return STRINGS.getString(key);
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

  private List<String> order(String menu) {
    return labels(new MainMenuFixture(autosaves).group(menu).entries());
  }

  @Test
  void ordersTheGameMenuFromCityFilesToQuit() {
    assertThat(order("menu.game"))
        .containsExactly(
            text("menu.game.new"),
            text("menu.game.load"),
            text("menu.game.samples"),
            text("menu.game.scenarios"),
            text("menu.game.recent_cities"),
            SEPARATOR,
            text("menu.game.save"),
            text("menu.game.save_as"),
            text("menu.game.restore_autosave"),
            text("menu.game.time_travel"),
            SEPARATOR,
            text("menu.game.highscores"),
            SEPARATOR,
            text("menu.game.settings"),
            SEPARATOR,
            text("menu.game.quit"));
  }

  @Test
  void groupsTheViewMenuByZoomWindowPartsAndDrawing() {
    assertThat(order("menu.view"))
        .containsExactly(
            text("menu.view.zoom_in"),
            text("menu.view.zoom_out"),
            SEPARATOR,
            text("menu.zones"),
            text("menu.overlays"),
            SEPARATOR,
            text("menu.view.budget"),
            text("menu.view.evaluation"),
            text("menu.view.graphs"),
            text("menu.view.tools"),
            text("menu.view.side_panel"),
            SEPARATOR,
            text("menu.view.smooth_scaling"),
            SEPARATOR,
            text("menu.view.animation"),
            text("menu.view.messages"),
            text("menu.view.notices"),
            text("menu.view.chalk_overlay"),
            SEPARATOR,
            text("menu.view.photo_mode"));
  }

  @Test
  void startsTheOptionsMenuWithTheDifficultyAndGroupsTheRest() {
    assertThat(order("menu.options"))
        .containsExactly(
            text("menu.difficulty"),
            SEPARATOR,
            text("menu.options.auto_budget"),
            text("menu.options.auto_bulldoze"),
            text("menu.options.auto_goto"),
            SEPARATOR,
            text("menu.options.mode"),
            SEPARATOR,
            text("menu.options.disasters"),
            text("menu.options.announce_scenario"),
            text("menu.options.sound"),
            text("menu.options.music"),
            text("menu.options.classic_mode_music"),
            text("menu.options.pie_menu"));
  }

  @Test
  void listsTheDifficultyFromEasiestToHardest() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    MenuGroup difficulty = (MenuGroup) game.group("menu.options").entries().getFirst();

    assertThat(labels(difficulty.entries()))
        .containsExactly(
            text("menu.difficulty.0"), text("menu.difficulty.1"), text("menu.difficulty.2"));
  }

  @Test
  void endsTheHelpMenuWithAbout() {
    assertThat(order("menu.help")).last().isEqualTo(text("menu.help.about"));
  }
}
