package micropolisj.presentation.client.persistence;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.persistence.NewerCityFileException;
import micropolisj.presentation.client.prompt.UserPrompts;

/** Reads saved cities and tells the player why a file cannot be opened. */
@RequiredArgsConstructor
public final class CityReader {
  private static final Logger LOG = System.getLogger(CityReader.class.getName());

  private final Supplier<City> cities;

  // whatever is wrong with a foreign file, the player gets a message
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  public Optional<City> read(File file, UserPrompts errors) {
    try {
      City city = cities.get();
      try (InputStream in = Files.newInputStream(file.toPath())) {
        city.getStorage().open(in);
      }
      return Optional.of(city);
    } catch (CityFileFormatException | RuntimeException e) {
      LOG.log(Level.ERROR, "Damaged or foreign city file " + file, e);
      errors.showError(CityFileNames.message("main.error_not_a_city", file));
      return Optional.empty();
    } catch (NewerCityFileException e) {
      LOG.log(Level.ERROR, "City file of a newer game " + file, e);
      errors.showError(CityFileNames.message("main.error_newer_city", file));
      return Optional.empty();
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot open city file " + file, e);
      errors.showError(CityFileNames.message("main.error_open_city", file));
      return Optional.empty();
    }
  }
}
