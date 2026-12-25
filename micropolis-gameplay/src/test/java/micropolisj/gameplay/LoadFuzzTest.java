package micropolisj.gameplay;

import static java.nio.charset.StandardCharsets.US_ASCII;

import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.run.RunStates;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * City files are untrusted input: whatever they contain, loading either succeeds with a city that
 * can be simulated or fails with an {@link IOException}. Runs the seed cities as regression tests;
 * set {@code JAZZER_FUZZ=1} to fuzz.
 */
// False positive: PMD does not know that a Jazzer @FuzzTest is a test case.
@SuppressWarnings("PMD.TestClassWithoutTestCases")
class LoadFuzzTest {

  private static final int CLASSIC_HEADER_LENGTH = 128;

  /** The length of a city in the classic layout, without the sections that follow it. */
  private static final int CLASSIC_LENGTH = 27_120;

  /** The length of a city that the C++ engine saved, with its map overlay. */
  private static final int OVERLAY_FILE_LENGTH = 51_120;

  @TempDir private Path dir;

  static Stream<Arguments> savedCities() {
    City town = TownFixture.town(1);
    TownFixture.tick(town, 1000);
    byte[] saved = town.getStorage().toBytes();
    town.getSettings().setMode(GameMode.MODERN);
    byte[] modern = town.getStorage().toBytes();
    town.getSettings().switchRule(CityRule.DECAYING_POWER_CROSSINGS, /* on= */ false);
    byte[] withoutRules = town.getStorage().toBytes();
    byte[] city = Arrays.copyOf(saved, CLASSIC_LENGTH);
    town.getBudget().getLoan().borrow(3_000);
    byte[] withLoan = town.getStorage().toBytes();
    byte[] truncatedLoan = withSection(city, 4, 1);
    byte[] negativeLoan = withSection(city, 8, -5, -7);
    town.getSettings().getGoals().choose(CityGoal.RECOVERY);
    byte[] withGoal = town.getStorage().toBytes();
    town.getRun().begin(RunStates.fresh());
    TownFixture.tick(town, 1000);
    byte[] withRun = town.getStorage().toBytes();
    byte[] truncatedRun = withSection(city, 4, "RUNS", 1);
    // version 1 and a number of years that the section does not hold
    byte[] hostileRun =
        withSection(city, 56, "RUNS", 1, 0, 1, 0, 0, 5, -1, 9, 1, -1, -1, -1, -1, 1_000_000);
    byte[] truncatedGoal = withSection(city, 12, "GOAL", 1, 2, 3);
    byte[] unknownGoals = withSection(city, 44, "GOAL", 1, 99, -1, 7, -1, 7, 5, -9, 0, -9, 1);
    byte[] truncatedTraffic = withSection(city, 100, "TRAF", 1, 2, 3);
    // one entry for the first cell and the number 1024, and a section that claims more than it
    // holds
    byte[] withExtendedTiles = withSection(city, 8, "XTIL", 1, 1024);
    byte[] truncatedExtendedTiles = withSection(city, 8, "XTIL", 2, 1024);
    byte[] withHeader = new byte[CLASSIC_HEADER_LENGTH + city.length];
    System.arraycopy(city, 0, withHeader, CLASSIC_HEADER_LENGTH, city.length);
    byte[] withOverlay = Arrays.copyOf(city, OVERLAY_FILE_LENGTH);
    byte[] allBitsSet = new byte[city.length];
    Arrays.fill(allBitsSet, (byte) 0xFF);
    byte[] largestPositiveValues = new byte[city.length];
    for (int i = 0; i < largestPositiveValues.length; i++) {
      largestPositiveValues[i] = (byte) (i % 2 == 0 ? 0x7F : 0xFF);
    }
    return Stream.of(
            saved,
            modern,
            withoutRules,
            withLoan,
            truncatedLoan,
            negativeLoan,
            withGoal,
            truncatedGoal,
            unknownGoals,
            withRun,
            truncatedRun,
            hostileRun,
            truncatedTraffic,
            withExtendedTiles,
            truncatedExtendedTiles,
            city,
            withHeader,
            withOverlay,
            allBitsSet,
            largestPositiveValues)
        .map(bytes -> Arguments.of((Object) bytes));
  }

  /**
   * The classic layout followed by one section LOAN that claims the length and holds the values.
   */
  private static byte[] withSection(byte[] city, int length, int... values) {
    return withSection(city, length, "LOAN", values);
  }

  private static byte[] withSection(byte[] city, int length, String tag, int... values) {
    ByteBuffer file = ByteBuffer.allocate(city.length + 14 + 8 + values.length * Integer.BYTES);
    file.put(city).put("SECTIONS".getBytes(US_ASCII)).putShort((short) 1);
    file.put(tag.getBytes(US_ASCII)).putInt(length);
    for (int value : values) {
      file.putInt(value);
    }
    return file.array();
  }

  @MethodSource("savedCities")
  @FuzzTest(maxDuration = "5m")
  void loadsAndSimulatesOrRejectsAnyFile(byte[] content) throws IOException {
    Path file = Files.write(dir.resolve("fuzzed.cty"), content);
    City city = new City(new Random(1));
    try {
      city.getStorage().open(new ByteArrayInputStream(Files.readAllBytes(file)));
    } catch (IOException rejected) {
      return;
    }
    TownFixture.tick(city, 64);
    city.getStorage().toBytes();
  }
}
