package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.text.GuiStrings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainMenuTest {
  private static final String GAME = "menu.game";
  private static final String OPTIONS = "menu.options";
  private static final String DISASTERS = "menu.disasters";
  private static final String HELP = "menu.help";

  @TempDir private Path autosaves;

  private MainMenuFixture fixture() {
    return new MainMenuFixture(autosaves);
  }

  @Test
  void hasTheMenusInTheUsualOrderWithoutUndo() {
    // no windows menu: the panels unfold in the window and the budget opens from the status bar
    assertThat(fixture().getMenu().menus())
        .extracting(MenuGroup::label)
        .containsExactly(text(GAME), text("menu.view"), text(OPTIONS), text(DISASTERS), text(HELP));
  }

  @Test
  void offersTheEditMenuWhenThePlayerAllowsUndo() {
    MainMenuFixture game = fixture();
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults().withUndo(true),
            InterpolationMode.BILINEAR);

    assertThat(game.getMenu().menus())
        .extracting(MenuGroup::label)
        .containsExactly(
            text(GAME),
            text("menu.edit"),
            text("menu.view"),
            text(OPTIONS),
            text(DISASTERS),
            text(HELP));
  }

  @Test
  void hidesTheSecretsBeforeTheFirstIsFound() {
    assertThat(fixture().group(HELP).entries())
        .extracting(entry -> ((MenuCommand) entry).label())
        .containsExactly(
            text("menu.help.manual"),
            text("menu.help.tutorial"),
            text("menu.help.updates"),
            text("menu.help.report"),
            text("menu.help.about"));
  }

  @Test
  void opensTheSecretsOnceOneIsFound() {
    MainMenuFixture game = fixture();
    game.getState().showSecrets(true);

    game.command(HELP, "menu.help.secrets").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("secrets");
  }

  @Test
  void asksForANewCityWhenNothingIsLost() {
    MainMenuFixture game = fixture();

    game.command(GAME, "menu.game.new").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("new");
  }

  @Test
  void keepsTheCityWhenThePlayerCancelsForANewOne() {
    MainMenuFixture game = fixture();
    game.getChanges().playerActed();

    game.command(GAME, "menu.game.new").action().run();

    assertThat(game.getWindows().getOpened()).isEmpty();
  }

  @Test
  void offersTheRestoreOfAutosavesOnlyWithOne() {
    assertThat(fixture().command(GAME, "menu.game.restore_autosave").enabled()).isFalse();
  }

  @Test
  void offersTheRestoreOfAutosavesWhenThereIsOne() {
    MainMenuFixture game = fixture();
    game.getState().showAutosaves(true);

    assertThat(game.command(GAME, "menu.game.restore_autosave").enabled()).isTrue();
  }

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }
}
