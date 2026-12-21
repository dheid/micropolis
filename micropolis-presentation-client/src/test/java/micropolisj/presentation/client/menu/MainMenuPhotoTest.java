package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The item of the View menu that starts photo mode, which needs no shortcut and no hover. */
class MainMenuPhotoTest {
  private static final String ITEM = "menu.view.photo_mode";

  @TempDir private Path autosaves;

  @Test
  void startsPhotoModeOnAChoiceOfTheItem() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.command("menu.view", ITEM).action().run();

    assertThat(game.getScreen().getViews().getPhoto().isActive()).isTrue();
  }

  @Test
  void enablesTheItem() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    assertThat(game.command("menu.view", ITEM).enabled()).isTrue();
  }
}
