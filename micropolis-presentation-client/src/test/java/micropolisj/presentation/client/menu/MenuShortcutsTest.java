package micropolisj.presentation.client.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.keys.Shortcut;
import org.junit.jupiter.api.Test;

class MenuShortcutsTest {
  private static final Shortcut SAVE = Shortcut.parse("ctrl S");

  private static MenuCommand command(Shortcut shortcut, boolean enabled) {
    return new MenuCommand(
        "Save",
        null,
        shortcut,
        CommandKind.PLAIN,
        MenuRole.ORDINARY,
        /* selected= */ false,
        enabled,
        () -> {});
  }

  private static List<MenuGroup> menusWith(MenuCommand command) {
    return List.of(
        new MenuGroup(
            "Game",
            null,
            List.of(new MenuSeparator(), new MenuGroup("More", null, List.of(command)))));
  }

  @Test
  void findsTheCommandOfAShortcutInASubmenu() {
    MenuCommand save = command(SAVE, /* enabled= */ true);

    assertThat(MenuShortcuts.commandFor(menusWith(save), SAVE)).contains(save);
  }

  @Test
  void ignoresADisabledCommand() {
    assertThat(MenuShortcuts.commandFor(menusWith(command(SAVE, /* enabled= */ false)), SAVE))
        .isEmpty();
  }

  @Test
  void ignoresOtherShortcuts() {
    assertThat(
            MenuShortcuts.commandFor(
                menusWith(command(SAVE, /* enabled= */ true)), Shortcut.parse("ctrl O")))
        .isEmpty();
  }
}
