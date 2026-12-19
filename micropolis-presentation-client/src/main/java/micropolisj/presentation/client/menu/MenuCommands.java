package micropolisj.presentation.client.menu;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.keys.Shortcut;
import micropolisj.presentation.client.prompt.ErrorReporter;
import org.jspecify.annotations.Nullable;

/** Creates localized menu entries whose actions report their failures. */
@RequiredArgsConstructor
public final class MenuCommands {
  private final ErrorReporter errors;

  /** Gets the key of each item that is chosen, for the report of a problem. */
  private final Consumer<String> journal;

  static MenuGroup group(String key, List<MenuEntry> entries) {
    return new MenuGroup(STRINGS.getString(key), mnemonic(key), entries);
  }

  MenuCommand plain(String key, Runnable action) {
    return command(key, CommandKind.PLAIN, /* selected= */ false, /* enabled= */ true, action);
  }

  /**
   * A command that asks the player; a failure after the answer is reported too, because the menu
   * does not wait for it.
   */
  MenuCommand asking(String key, Supplier<? extends CompletionStage<?>> question, boolean enabled) {
    return command(
        key,
        CommandKind.PLAIN,
        /* selected= */ false,
        enabled,
        () -> errors.reportFailureOf(question.get()));
  }

  MenuCommand check(String key, boolean selected, Runnable action) {
    return command(key, CommandKind.CHECK, selected, /* enabled= */ true, action);
  }

  MenuCommand radio(String key, boolean selected, Runnable action) {
    return command(key, CommandKind.RADIO, selected, /* enabled= */ true, action);
  }

  /**
   * A command that asks the player, with a text that is not in the bundle, such as a file name,
   * which the journal does not get.
   */
  MenuCommand named(
      String key,
      String label,
      @Nullable Shortcut shortcut,
      Supplier<? extends CompletionStage<?>> question) {
    return new MenuCommand(
        label,
        null,
        shortcut,
        CommandKind.PLAIN,
        MenuRole.ORDINARY,
        /* selected= */ false,
        /* enabled= */ true,
        () -> {
          journal.accept(key);
          errors.guard(() -> errors.reportFailureOf(question.get()));
        });
  }

  /** A command that cannot run, as a placeholder for an empty menu. */
  static MenuCommand placeholder(String key) {
    return new MenuCommand(
        STRINGS.getString(key),
        null,
        null,
        CommandKind.PLAIN,
        MenuRole.ORDINARY,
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
        MenuRole.ofKey(key),
        selected,
        enabled,
        () -> {
          journal.accept(key);
          errors.guard(action);
        });
  }

  private static @Nullable Character mnemonic(String key) {
    return STRINGS.containsKey(key + ".key") ? STRINGS.getString(key + ".key").charAt(0) : null;
  }

  static @Nullable Shortcut shortcut(String key) {
    return STRINGS.containsKey(key + ".shortcut")
        ? Shortcut.parse(STRINGS.getString(key + ".shortcut"))
        : null;
  }
}
