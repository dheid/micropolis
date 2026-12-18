package micropolisj.presentation.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Splits the commands of the application menu of macOS (about, settings, quit) from the menus of
 * the game, for a front end whose system shows them in that menu.
 */
public final class ApplicationMenu {

  private ApplicationMenu() {}

  /** The enabled command of {@code menus}, submenus included, that has the {@code role}. */
  public static Optional<MenuCommand> commandFor(List<MenuGroup> menus, MenuRole role) {
    return menus.stream()
        .map(group -> commandIn(group.entries(), role))
        .flatMap(Optional::stream)
        .findFirst();
  }

  /**
   * The {@code menus} without the commands of the application menu, without separators that no
   * longer separate anything, and without menus left empty.
   */
  public static List<MenuGroup> gameMenus(List<MenuGroup> menus) {
    return menus.stream()
        .map(ApplicationMenu::withoutApplicationCommands)
        .filter(group -> !group.entries().isEmpty())
        .toList();
  }

  private static Optional<MenuCommand> commandIn(List<MenuEntry> entries, MenuRole role) {
    return entries.stream()
        .map(entry ->
            switch (entry) {
              case MenuCommand command when command.enabled() && command.role() == role ->
                  Optional.of(command);
              case MenuGroup group -> commandIn(group.entries(), role);
              default -> Optional.<MenuCommand>empty();
            })
        .flatMap(Optional::stream)
        .findFirst();
  }

  private static MenuGroup withoutApplicationCommands(MenuGroup group) {
    List<MenuEntry> kept = new ArrayList<>();
    for (MenuEntry entry : group.entries()) {
      switch (entry) {
        case MenuCommand command when command.role() != MenuRole.ORDINARY -> {
          // shown by the application menu
        }
        case MenuGroup submenu -> {
          MenuGroup rest = withoutApplicationCommands(submenu);
          if (!rest.entries().isEmpty()) {
            kept.add(rest);
          }
        }
        case MenuSeparator separator -> {
          if (!kept.isEmpty() && !(kept.getLast() instanceof MenuSeparator)) {
            kept.add(separator);
          }
        }
        case MenuCommand command -> kept.add(command);
      }
    }
    if (!kept.isEmpty() && kept.getLast() instanceof MenuSeparator) {
      kept.removeLast();
    }
    return new MenuGroup(group.label(), group.mnemonic(), kept);
  }
}
