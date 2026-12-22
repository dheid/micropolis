package micropolisj.presentation.client.newcity;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.maplook.GraphicsSet;
import micropolisj.presentation.client.maplook.ShownMode;

/**
 * What the "new city" window shows of a recent city: its map [tiles] for a thumbnail and its
 * [cityTime], read from its file.
 *
 * @param tiles the map of the city
 * @param cityTime the time of the city in weeks, for its date
 * @param graphics the pictures of the mode the city plays in
 */
public record RecentCityPreview(TileView tiles, int cityTime, GraphicsSet graphics) {
  /** Reads the city in {@code file}; empty if it cannot be read, as the preview is no must. */
  public static Optional<RecentCityPreview> read(Path file) {
    // a seeded city, because the preview only looks at the loaded state
    City city = new City(new Random(0));
    try (InputStream in = Files.newInputStream(file)) {
      city.getStorage().open(in);
    } catch (IOException e) {
      return Optional.empty();
    }
    return Optional.of(
        new RecentCityPreview(
            city.getMapSource().tiles(),
            city.getSimulation().time().getCityTime(),
            ShownMode.graphicsOf(city.getSettings().getOptions())));
  }
}
