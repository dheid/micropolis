package micropolisj.engine;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * City files are untrusted input: whatever they contain, loading either succeeds with a city that
 * can be simulated or fails with an {@link IOException}. Runs the seed cities as regression tests;
 * set {@code JAZZER_FUZZ=1} to fuzz.
 */
class LoadFuzzTest {

  private static final int CLASSIC_HEADER_LENGTH = 128;

  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  /** The length of a city that the C++ engine saved, with its map overlay. */
  private static final int OVERLAY_FILE_LENGTH = 51_120;

  @TempDir static Path dir;

  static Stream<Arguments> savedCities() throws IOException {
    File file = dir.resolve("seed.cty").toFile();
    Micropolis town = TestTown.town(1);
    TestTown.tick(town, 1000);
    town.save(file);
    byte[] saved = Files.readAllBytes(file.toPath());
    byte[] city = Arrays.copyOf(saved, CLASSIC_LENGTH);
    byte[] withHeader = new byte[CLASSIC_HEADER_LENGTH + city.length];
    System.arraycopy(city, 0, withHeader, CLASSIC_HEADER_LENGTH, city.length);
    byte[] withOverlay = Arrays.copyOf(city, OVERLAY_FILE_LENGTH);
    byte[] allBitsSet = new byte[city.length];
    Arrays.fill(allBitsSet, (byte) 0xFF);
    byte[] largestPositiveValues = new byte[city.length];
    for (int i = 0; i < largestPositiveValues.length; i++) {
      largestPositiveValues[i] = (byte) (i % 2 == 0 ? 0x7F : 0xFF);
    }
    return Stream.of(saved, city, withHeader, withOverlay, allBitsSet, largestPositiveValues)
        .map(bytes -> Arguments.of((Object) bytes));
  }

  @MethodSource("savedCities")
  @FuzzTest(maxDuration = "5m")
  void loadsAndSimulatesOrRejectsAnyFile(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("fuzzed.cty"), content);
    Micropolis city = new Micropolis(new Random(1));
    try {
      city.load(file.toFile());
    } catch (IOException rejected) {
      return;
    }
    TestTown.tick(city, 64);
    city.toBytes();
  }
}
