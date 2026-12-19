package micropolisj.presentation.client.game;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.net.URI;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Predicate;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.text.ManualAddress;
import org.jspecify.annotations.Nullable;

/** Opens the manual of the website, as the Help menu does. */
public final class ManualOpening {
  private ManualOpening() {}

  /**
   * Opens the manual in the language of {@code locale} with {@code browser}, which answers whether
   * it started. If it did not, the player is shown the address; the stage completes once that is
   * closed.
   */
  public static CompletionStage<@Nullable Void> openManual(
      Predicate<URI> browser, UserPrompts prompts, Locale locale) {
    String address = ManualAddress.forLocale(locale);
    if (browser.test(URI.create(address))) {
      return CompletableFuture.completedStage(null);
    }
    return prompts.showInformation(
        STRINGS.getString("menu.help.manual"),
        STRINGS.getString("about.no_browser") + "\n" + address);
  }
}
