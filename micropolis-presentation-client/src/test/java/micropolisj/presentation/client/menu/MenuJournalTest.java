package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the journal for a problem report gets of the menu. */
class MenuJournalTest {

  @TempDir private Path autosaves;
  private MainMenuFixture game;

  @BeforeEach
  void openTheGame() {
    game = new MainMenuFixture(autosaves);
  }

  @Test
  void notesTheKeyOfTheChosenItem() {
    game.command("menu.help", "menu.help.about").action().run();

    assertThat(game.getChosen()).containsExactly("menu.help.about");
  }

  @Test
  void notesARecentCityWithoutTheNameOfItsFile() {
    game.getSettings().addRecentCity(autosaves.resolve("jdoe.cty").toString());
    game.getState().showRecentCities(game.getSettings().getRecentCities());
    MenuGroup recent =
        game.group("menu.game").entries().stream()
            .filter(MenuGroup.class::isInstance)
            .map(MenuGroup.class::cast)
            .findFirst()
            .orElseThrow();

    ((MenuCommand) recent.entries().getFirst()).action().run();

    assertThat(game.getChosen()).containsExactly("menu.game.recent_cities");
  }
}
