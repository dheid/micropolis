package micropolisj.gameplay.checkpoint;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.Random;
import java.util.stream.Stream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Checkpoints in files are untrusted input: whatever they contain, reading either succeeds with a
 * city that can be simulated or fails with an {@link IOException}. Runs the seeds as regression
 * tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class CheckpointFuzzTest {

  static Stream<Arguments> checkpoints() throws IOException {
    byte[] saved = CheckpointCodecTest.bytes(CheckpointCodecTest.busyCheckpoint());
    byte[] allBitsSet = saved.clone();
    for (int i = allBitsSet.length - 1000; i < allBitsSet.length; i++) {
      allBitsSet[i] = (byte) 0xFF;
    }
    return Stream.of(saved, allBitsSet).map(bytes -> Arguments.of((Object) bytes));
  }

  @MethodSource("checkpoints")
  @FuzzTest(maxDuration = "5m")
  void restoresAndSimulatesOrRejectsAnyBytes(byte[] content) throws IOException {
    City city = new City(new Random(1));
    try {
      city.getStorage().getCheckpoints().restore(CheckpointCodecTest.read(content));
    } catch (IOException rejected) {
      return;
    }
    TownFixture.tick(city, 64);
    city.getStorage().toBytes();
  }
}
