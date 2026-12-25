package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.ByteArrayInputStream;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Records come from other people: whatever moves they hold, a replay gives a result or a {@link
 * ReplayException}. Runs the seeds as regression tests; set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class ReplayFuzzTest {

  private static final int SEED_COUNT = 40;
  private static final int SEED_BYTES = 600;

  /** How often the replay may ask before it is stopped, which bounds the time of one record. */
  private static final int STEPS = 20_000;

  private static final byte[] SCENARIO_FILE = mapFile();

  private static byte[] mapFile() {
    City drawn = new City(new Random(3));
    new MapGenerator(drawn.getCityMap(), drawn.getRandom(), drawn.getMapEvents()).generateNewCity();
    return drawn.getStorage().toBytes();
  }

  static Stream<Arguments> seeds() {
    Random random = new Random(11);
    return Stream.generate(
            () -> {
              byte[] seed = new byte[SEED_BYTES];
              random.nextBytes(seed);
              return Arguments.of((Object) seed);
            })
        .limit(SEED_COUNT);
  }

  @MethodSource("seeds")
  @FuzzTest(maxDuration = "1m")
  void replaysOrRefusesAnyRecord(byte[] content) {
    RunReplayer replayer = new RunReplayer(scenario -> new ByteArrayInputStream(SCENARIO_FILE));
    AtomicInteger asked = new AtomicInteger();
    try {
      replayer.replay(FuzzedRecords.from(content), () -> asked.incrementAndGet() > STEPS);
    } catch (ReplayException e) {
      // a record may be refused, but with a reason
      assertThat(e.getProblem()).isNotNull();
    }
  }
}
