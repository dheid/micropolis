package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.foundation.map.MapState;
import micropolisj.presentation.client.minimap.ViewFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The items of the View menu that show the maps of the small map, the budget and the panels. */
class MainMenuViewsTest {
  @TempDir private Path autosaves;

  private static MenuCommand item(MainMenuFixture game, String key) {
    return find(game.group("menu.view"), STRINGS.getString(key))
        .orElseThrow(() -> new AssertionError(key));
  }

  private static Optional<MenuCommand> find(MenuGroup group, String label) {
    for (MenuEntry entry : group.entries()) {
      if (entry instanceof MenuCommand command && command.label().equals(label)) {
        return Optional.of(command);
      }
      if (entry instanceof MenuGroup submenu && find(submenu, label).isPresent()) {
        return find(submenu, label);
      }
    }
    return Optional.empty();
  }

  @Test
  void ticksTheMapThatAnItemChose() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    item(game, "menu.overlays.CRIME_OVERLAY").action().run();

    assertThat(item(game, "menu.overlays.CRIME_OVERLAY").selected()).isTrue();
  }

  @Test
  void drawsTheMenuAgainWhenTheMapChanges() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    List<String> calls = new ArrayList<>();
    game.getMenu().subscribe(() -> calls.add("again"));

    game.getScreen().getViews().getMiniMap().select(MapState.RESIDENTIAL);

    assertThat(calls).containsExactly("again");
  }

  @Test
  void keepsTheMenuWhenOnlyTheViewMoves() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    List<String> calls = new ArrayList<>();
    game.getMenu().subscribe(() -> calls.add("again"));

    game.getScreen().getViewport().scrollTo(new ViewFrame(5, 6, 7, 8));

    assertThat(calls).isEmpty();
  }

  @Test
  void opensTheBudget() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    item(game, "menu.view.budget").action().run();

    assertThat(game.getWindows().getOpened()).containsExactly("budget");
  }

  @Test
  void showsTheGraphs() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    item(game, "menu.view.graphs").action().run();

    assertThat(game.getScreen().getViews().getGraphs().isFolded()).isFalse();
  }

  @Test
  void foldsTheTools() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    item(game, "menu.view.tools").action().run();

    assertThat(game.getScreen().getViews().getTools().isFolded()).isTrue();
  }

  @Test
  void unticksTheSidePanelThatItsDividerFolded() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    game.getScreen().getViews().getSide().toggle();

    assertThat(item(game, "menu.view.side_panel").selected()).isFalse();
  }

  @Test
  void foldsTheShownEvaluation() {
    MainMenuFixture game = new MainMenuFixture(autosaves);

    item(game, "menu.view.evaluation").action().run();

    assertThat(game.getScreen().getViews().getSidePanel().view().evaluationFolded()).isTrue();
  }
}
