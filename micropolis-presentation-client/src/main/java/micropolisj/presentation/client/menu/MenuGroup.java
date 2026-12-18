package micropolisj.presentation.client.menu;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A menu, in the menu bar or inside another menu.
 *
 * @param label the localized text
 * @param mnemonic the letter that opens it when the menu is open, if it has one
 * @param entries what it holds, in order
 */
public record MenuGroup(String label, @Nullable Character mnemonic, List<MenuEntry> entries)
    implements MenuEntry {

  public MenuGroup {
    entries = List.copyOf(entries);
  }
}
