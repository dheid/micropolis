package micropolisj.presentation.client.newcity;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.persistence.CityFileNames;

/** The recently played cities that the "new city" window offers to continue. */
public final class RecentCityOffer {
  /** As many as the right column of the window shows without scrolling. */
  private static final int MAX_CITIES = 5;

  private RecentCityOffer() {}

  /**
   * The cities of {@code recentPaths}, most recent first, whose files still exist, at most five.
   */
  public static List<RecentCity> recentCities(List<String> recentPaths, CityFileTimes times) {
    return recentPaths.stream()
        .map(path -> recentCity(path, times))
        .flatMap(Optional::stream)
        .limit(MAX_CITIES)
        .toList();
  }

  private static Optional<RecentCity> recentCity(String path, CityFileTimes times) {
    return times
        .saved(Path.of(path))
        .map(saved -> new RecentCity(path, CityFileNames.name(new File(path)), saved));
  }
}
