package micropolisj.presentation.client.setting;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.persistence.CityFileNames;

/** The city used last, which the player may continue at the start. */
@RequiredArgsConstructor
public final class LastCity {
  private final UserSettings settings;

  /** Opens a city and answers whether that worked; it reports and forgets one that it cannot. */
  private final Function<File, CompletionStage<Boolean>> opener;

  public Optional<String> name() {
    return file().map(CityFileNames::name);
  }

  /**
   * Opens it.
   *
   * @return whether a city was opened, once that is decided
   */
  public CompletionStage<Boolean> open() {
    return file().map(opener).orElseGet(() -> completedStage(false));
  }

  /**
   * Continues without asking if the player wants that and it works, otherwise asks.
   *
   * @return whether the city was continued, once that is decided
   */
  public CompletionStage<Boolean> resumeOr(Runnable askPlayer) {
    CompletionStage<Boolean> resumed =
        settings.getOptions().resumeLastCity() ? open() : completedStage(false);
    return resumed.thenApply(opened -> {
      if (!opened) {
        askPlayer.run();
      }
      return opened;
    });
  }

  private Optional<File> file() {
    return settings.getRecentCities().stream().findFirst().map(File::new);
  }
}
