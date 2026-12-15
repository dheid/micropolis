package micropolisj.presentation.client.setting;

import java.io.File;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.persistence.CityFileNames;

/** The city used last, which the player may continue at the start. */
@RequiredArgsConstructor
public final class LastCity {
  private final UserSettings settings;

  /** Opens a city and answers whether that worked; it reports and forgets one that it cannot. */
  private final Predicate<File> opener;

  public Optional<String> name() {
    return file().map(CityFileNames::name);
  }

  /**
   * Opens it.
   *
   * @return whether a city was opened
   */
  public boolean open() {
    return file().map(opener::test).orElse(false);
  }

  /** Continues without asking if the player wants that and it works, otherwise asks. */
  public void resumeOr(Runnable askPlayer) {
    if (!settings.getOptions().resumeLastCity() || !open()) {
      askPlayer.run();
    }
  }

  private Optional<File> file() {
    return settings.getRecentCities().stream().findFirst().map(File::new);
  }
}
