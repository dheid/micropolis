package micropolisj.presentation.client.game;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;

import java.net.URI;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import micropolisj.presentation.client.prompt.ReleasePrompts;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.update.UpdateCheck;
import micropolisj.presentation.client.update.UpdateResult;
import micropolisj.presentation.client.update.UpdateStatus;
import org.jspecify.annotations.Nullable;

/** Checks for a newer release, as the Help menu does, and tells the player the result. */
public final class UpdateAnnouncement {
  private UpdateAnnouncement() {}

  /**
   * Asks GitHub on {@code background}, so that the game stays usable, and passes the result to
   * {@code announce} on {@code eventThread}; the stage completes when the player is done with it.
   */
  public static CompletionStage<@Nullable Void> check(
      UpdateCheck check,
      Executor background,
      Executor eventThread,
      Function<UpdateResult, CompletionStage<@Nullable Void>> announce) {
    return CompletableFuture.supplyAsync(check::run, background)
        .thenComposeAsync(announce, eventThread);
  }

  /**
   * Tells the player the result: a newer release is offered with a button that opens its page with
   * {@code browser}; if that does not start, the player is shown the address.
   */
  public static CompletionStage<@Nullable Void> announce(
      UpdateResult result, ReleasePrompts releases, UserPrompts prompts, Predicate<URI> browser) {
    if (result.status() != UpdateStatus.NEWER) {
      return prompts.showInformation(
          STRINGS.getString("menu.help.updates"),
          STRINGS.getString("update." + result.status().name().toLowerCase(Locale.ROOT)));
    }
    return releases
        .confirmOpenRelease(result.version())
        .thenCompose(open -> open ? open(result.address(), prompts, browser) : done());
  }

  private static CompletionStage<@Nullable Void> open(
      String address, UserPrompts prompts, Predicate<URI> browser) {
    if (browser.test(URI.create(address))) {
      return done();
    }
    return prompts.showInformation(
        STRINGS.getString("menu.help.updates"),
        STRINGS.getString("about.no_browser") + "\n" + address);
  }

  private static CompletionStage<@Nullable Void> done() {
    return CompletableFuture.completedStage(null);
  }
}
