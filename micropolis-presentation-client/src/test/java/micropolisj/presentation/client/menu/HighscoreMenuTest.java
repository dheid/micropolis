package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The entry of the highscores. */
class HighscoreMenuTest {
  @TempDir private Path autosaves;

  @Test
  void opensTheHighscores() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command("menu.game", "menu.game.highscores").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("highscores");
  }
}
