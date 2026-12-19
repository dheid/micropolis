package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MenuStateTest {
  private static final String GAME = "menu.game";

  @TempDir private Path autosaves;

  private static MenuGroup recent(MainMenuFixture game) {
    return game.group(GAME).entries().stream()
        .filter(MenuGroup.class::isInstance)
        .map(MenuGroup.class::cast)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void showsAPlaceholderWithoutRecentCities() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    MenuCommand none = (MenuCommand) recent(game).entries().get(0);

    assertThat(none.enabled()).isFalse();
  }

  @Test
  void listsTheRecentCitiesByFileName() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getState().showRecentCities(List.of("/cities/Berlin.cty", "/cities/Rome.cty"));

    assertThat(recent(game).entries())
        .filteredOn(MenuCommand.class::isInstance)
        .extracting(entry -> ((MenuCommand) entry).label())
        .startsWith("Berlin.cty", "Rome.cty");
  }

  @Test
  void clearsTheRecentCities() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getSettings().addRecentCity("/cities/Berlin.cty");
    game.getState().showRecentCities(game.getSettings().getRecentCities());
    List<MenuEntry> entries = recent(game).entries();

    ((MenuCommand) entries.get(entries.size() - 1)).action().run();

    assertThat(game.getSettings().getRecentCities()).isEmpty();
  }

  @Test
  void callsBackWhenTheStateChanges() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    int[] calls = new int[1];
    game.getMenu().subscribe(() -> calls[0]++);

    game.getState().showSecrets(true);

    assertThat(calls[0]).isEqualTo(1);
  }

  @Test
  void offersTheReturnToTheCheckpointOnlyWithOne() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    assertThat(game.command(GAME, "menu.game.restore_checkpoint").enabled()).isFalse();
  }

  @Test
  void offersTheReturnToTheCheckpointOnceThereIsOne() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getState().showCheckpoint(true);

    assertThat(game.command(GAME, "menu.game.restore_checkpoint").enabled()).isTrue();
  }

  @Test
  void stopsCallingBackAfterUnsubscribing() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    int[] calls = new int[1];
    Runnable unsubscribe = game.getMenu().subscribe(() -> calls[0]++);
    unsubscribe.run();

    game.getState().showSecrets(true);

    assertThat(calls[0]).isZero();
  }
}
