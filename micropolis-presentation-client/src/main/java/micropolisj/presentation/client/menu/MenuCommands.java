package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.keys.Shortcut;
import micropolisj.presentation.client.prompt.ErrorReporter;
import org.jspecify.annotations.Nullable;

/** Creates localized menu entries whose actions report their failures. */
@RequiredArgsConstructor
final class MenuCommands {
  private final ErrorReporter errors;

  static MenuGroup group(String key, List<MenuEntry> entries) {
    return new MenuGroup(STRINGS.getString(key), mnemonic(key), entries);
  }

  MenuCommand plain(String key, Runnable action) {
    return command(key, CommandKind.PLAIN, /* selected= */ false, /* enabled= */ true, action);
  }

  MenuCommand plain(String key, Runnable action, boolean enabled) {
    return command(key, CommandKind.PLAIN, /* selected= */ false, enabled, action);
  }

  MenuCommand check(String key, boolean selected, Runnable action) {
    return command(key, CommandKind.CHECK, selected, /* enabled= */ true, action);
  }

  MenuCommand radio(String key, boolean selected, Runnable action) {
    return command(key, CommandKind.RADIO, selected, /* enabled= */ true, action);
  }

  /** A command with a text that is not in the bundle, such as the name of a file. */
  MenuCommand named(String label, Runnable action) {
    return new MenuCommand(
        label,
        null,
        null,
        CommandKind.PLAIN,
        /* selected= */ false,
        /* enabled= */ true,
        () -> errors.guard(action));
  }

  /** A command that cannot run, as a placeholder for an empty menu. */
  static MenuCommand placeholder(String key) {
    return new MenuCommand(
        STRINGS.getString(key),
        null,
        null,
        CommandKind.PLAIN,
        /* selected= */ false,
        /* enabled= */ false,
        () -> {});
  }

  private MenuCommand command(
      String key, CommandKind kind, boolean selected, boolean enabled, Runnable action) {
    return new MenuCommand(
        STRINGS.getString(key),
        mnemonic(key),
        shortcut(key),
        kind,
        selected,
        enabled,
        () -> errors.guard(action));
  }

  private static @Nullable Character mnemonic(String key) {
    return STRINGS.containsKey(key + ".key") ? STRINGS.getString(key + ".key").charAt(0) : null;
  }

  private static @Nullable Shortcut shortcut(String key) {
    return STRINGS.containsKey(key + ".shortcut")
        ? Shortcut.parse(STRINGS.getString(key + ".shortcut"))
        : null;
  }
}
