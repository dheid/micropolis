package micropolisj.presentation.client.menu;

import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.keys.Shortcut;

/**
 * Finds the command a shortcut of the menus runs, for a front end that has no menu accelerators.
 */
public final class MenuShortcuts {

  private MenuShortcuts() {}

  /** The enabled command of {@code menus}, submenus included, that {@code shortcut} runs. */
  public static Optional<MenuCommand> commandFor(List<MenuGroup> menus, Shortcut shortcut) {
    return menus.stream()
        .map(group -> commandIn(group.entries(), shortcut))
        .flatMap(Optional::stream)
        .findFirst();
  }

  private static Optional<MenuCommand> commandIn(List<MenuEntry> entries, Shortcut shortcut) {
    for (MenuEntry entry : entries) {
      Optional<MenuCommand> found =
          switch (entry) {
            case MenuCommand command
                when command.enabled() && shortcut.equals(command.shortcut()) ->
                Optional.of(command);
            case MenuGroup group -> commandIn(group.entries(), shortcut);
            default -> Optional.empty();
          };
      if (found.isPresent()) {
        return found;
      }
    }
    return Optional.empty();
  }
}
