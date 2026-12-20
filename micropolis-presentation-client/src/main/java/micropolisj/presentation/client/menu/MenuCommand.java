package micropolisj.presentation.client.menu;

import lombok.With;
import micropolisj.presentation.client.keys.Shortcut;
import org.jspecify.annotations.Nullable;

/**
 * A menu item that does something.
 *
 * @param label the localized text
 * @param mnemonic the letter that opens it when the menu is open, if it has one
 * @param shortcut the key that runs it without the menu, if it has one
 * @param kind how it shows its state
 * @param role what it is to the system, which may show it elsewhere
 * @param selected whether a check or radio item is ticked
 * @param enabled whether the player can run it now
 * @param action runs it; it reports its own failures
 */
public record MenuCommand(
    String label,
    @Nullable Character mnemonic,
    @Nullable Shortcut shortcut,
    CommandKind kind,
    MenuRole role,
    boolean selected,
    @With boolean enabled,
    Runnable action)
    implements MenuEntry {}
