package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.keys.Shortcut;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Keeps every menu item reachable by a key of its own, so that a new item cannot miss one. */
class MenuShortcutCoverageTest {
  private static final String SHORTCUT_SUFFIX = ".shortcut";

  @TempDir private Path autosaves;

  private final List<MenuCommand> commands = new ArrayList<>();

  @BeforeEach
  void collectEveryItemTheMenusCanOffer() {
    MainMenuFixture game = new MainMenuFixture(autosaves);
    game.getState()
        .showOptions(
            game.getCity().getSettings().getOptions(),
            GameOptions.defaults().withUndo(true),
            InterpolationMode.NEAREST_NEIGHBOR);
    game.getState().showSecrets(true);
    game.getState().showAutosaves(true);
    game.getState().showRecentCities(List.of("first.cty", "second.cty"));
    collect(game.getMenu().menus());
  }

  private void collect(Collection<? extends MenuEntry> entries) {
    for (MenuEntry entry : entries) {
      if (entry instanceof MenuCommand command) {
        commands.add(command);
      } else if (entry instanceof MenuGroup group) {
        collect(group.entries());
      }
    }
  }

  @Test
  void everyMenuItemHasAShortcut() {
    assertThat(commands).filteredOn(command -> command.shortcut() == null).isEmpty();
  }

  @Test
  void noShortcutOfTheMenusIsUsedTwice() {
    Map<Shortcut, Long> uses =
        commands.stream()
            .map(MenuCommand::shortcut)
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

    assertThat(uses.entrySet()).filteredOn(use -> use.getValue() > 1).isEmpty();
  }

  @Test
  void noShortcutOfTheMenusIsAKeyOfTheMainWindow() {
    Set<Shortcut> windowKeys = new HashSet<>();
    for (String key : STRINGS.keySet()) {
      // the zoom keys of the window are the shortcuts of the View menu, shown there on purpose
      if (key.startsWith("main.") && key.endsWith(SHORTCUT_SUFFIX) && !key.contains("zoom")) {
        windowKeys.addAll(Shortcut.parseAll(STRINGS.getString(key)));
      }
    }

    assertThat(commands).filteredOn(command -> windowKeys.contains(command.shortcut())).isEmpty();
  }
}
