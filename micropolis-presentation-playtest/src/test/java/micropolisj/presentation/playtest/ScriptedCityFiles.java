package micropolisj.presentation.playtest;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CheckpointCodec;

/** Opens the city files that scripts build, and those that ship with the game. */
final class ScriptedCityFiles {

  private ScriptedCityFiles() {}

  /** The city that the scripts saved to the folder under the name. */
  static City built(Path folder, String name) throws IOException {
    return open(Files.newInputStream(folder.resolve(name)));
  }

  /** The city that ships with the game at the given resource path. */
  static City shipped(String resource) throws IOException {
    return open(BerlinCityFiles.class.getResourceAsStream(resource));
  }

  /** The settled city that ships with the game at the given resource path. */
  static City shippedCheckpoint(String resource) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source =
        checkNotNull(
            ScriptedCityFiles.class.getResourceAsStream(resource), "The city file is missing")) {
      city.getStorage().getCheckpoints().restore(CheckpointCodec.read(new DataInputStream(source)));
    }
    return city;
  }

  static List<Integer> tiles(City city) {
    return IntStream.range(0, city.getCityMap().getHeight())
        .flatMap(y ->
            IntStream.range(0, city.getCityMap().getWidth())
                .map(x -> city.getCityMap().getTile(x, y)))
        .boxed()
        .toList();
  }

  private static City open(InputStream file) throws IOException {
    City city = new City(new Random(1));
    try (InputStream source = checkNotNull(file, "The city file is missing")) {
      city.getStorage().open(source);
    }
    return city;
  }
}
