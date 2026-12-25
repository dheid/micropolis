package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkState;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Properties;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.presentation.client.scenario.ShippedScenario;

/**
 * The stored records of the replay tests and the values they must give. Records are read as bytes,
 * never as text; they are the files {@code <name>.moves} under {@code src/test/resources/runs}, and
 * {@code expected.properties} beside them holds the values.
 */
final class RecordedRuns {

  static final String TOWN = "town-ten-years";
  static final String SCENARIO = "scenario-bern-won";
  static final String EXPECTED_FILE = "expected.properties";

  static final String TOWN_CITY = "town.citySha256";
  static final String TOWN_POINTS = "town.pointsAfterTenYears";
  static final String SCENARIO_CITY = "scenario.citySha256";
  static final String SCENARIO_POINTS = "scenario.winPoints";

  /** The years of the town record; the last one closes with its last frame. */
  static final int TOWN_YEARS = 10;

  /** Names the way out in plain words; every failing check of a stored run shows it. */
  static final String RENEW_HINT =
      "The simulation now gives another result for a stored run. If that was not intended, undo"
          + " the change. If it was, raise SimulationVersion.CURRENT by one, record the runs anew"
          + " with RECORD_RUNS=1 ./gradlew -p micropolis-presentation-playtest test --tests"
          + " '*RunRecorderTest' --rerun, and say in the pull request that runs under way can no"
          + " longer be published and that earlier results are not comparable.";

  /** The folder the recorder writes into, relative to the module, where the tests run. */
  static final Path DIRECTORY = Path.of("src", "test", "resources", "runs");

  private RecordedRuns() {}

  static byte[] bytes(String name) {
    try (InputStream in = RecordedRuns.class.getResourceAsStream("/runs/" + name + ".moves")) {
      checkState(in != null, "Missing the stored record %s; record the runs anew", name);
      return in.readAllBytes();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the stored record " + name, e);
    }
  }

  static SavedRun saved(String name) throws CityFileFormatException {
    return MoveCodec.decode(bytes(name));
  }

  /** The replay of a stored record. */
  static ReplayResult replay(String name) throws CityFileFormatException {
    return replay(bytes(name));
  }

  /** The replay of the bytes of a record, which takes the shipped scenario files. */
  static ReplayResult replay(byte[] record) throws CityFileFormatException {
    try {
      return new RunReplayer(ShippedScenario::shippedFile)
          .replay(MoveCodec.decode(record).run(), () -> false);
    } catch (ReplayException e) {
      throw new AssertionError(RENEW_HINT + " The replay refused the moves: " + e.getMessage(), e);
    }
  }

  /** A value of {@code expected.properties}. */
  static String expected(String key) {
    Properties values = new Properties();
    try (Reader reader =
        new InputStreamReader(
            RecordedRuns.class.getResourceAsStream("/runs/" + EXPECTED_FILE), UTF_8)) {
      values.load(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the expected values", e);
    }
    return values.getProperty(key);
  }
}
