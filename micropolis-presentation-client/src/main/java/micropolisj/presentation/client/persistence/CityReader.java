package micropolisj.presentation.client.persistence;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.persistence.NewerCityFileException;
import micropolisj.presentation.client.prompt.UserPrompts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads saved cities, lets the run of an older file count as gone back, and tells the player why a
 * file cannot be opened.
 */
@RequiredArgsConstructor
public final class CityReader {
  private static final Logger LOG = LoggerFactory.getLogger(CityReader.class);

  private final Supplier<City> cities;

  private final SeenRunMemory seenRuns;

  /**
   * Reads the city in {@code file}.
   *
   * @return the city, or empty after the player closed the message why it cannot be opened
   */
  // whatever is wrong with a foreign file, the player gets a message
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  public CompletionStage<Optional<City>> read(File file, UserPrompts errors) {
    try {
      City city = cities.get();
      try (InputStream in = Files.newInputStream(file.toPath())) {
        city.getStorage().open(in);
      }
      // before anything reads the run of the city
      return seenRuns.opened(city.getRun()).thenApply(compared -> Optional.of(city));
    } catch (CityFileFormatException | RuntimeException e) {
      LOG.error("Damaged or foreign city file {}", file, e);
      return refused(errors, CityFileNames.message("main.error_not_a_city", file));
    } catch (NewerCityFileException e) {
      LOG.error("City file of a newer game {}", file, e);
      return refused(errors, CityFileNames.message("main.error_newer_city", file));
    } catch (IOException e) {
      LOG.error("Cannot open city file {}", file, e);
      return refused(errors, CityFileNames.message("main.error_open_city", file));
    }
  }

  private static CompletionStage<Optional<City>> refused(UserPrompts errors, String message) {
    return errors.showError(message).thenApply(closed -> Optional.empty());
  }
}
