package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.IntPredicate;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.statistics.ChronicleContent;
import micropolisj.gameplay.statistics.History;
import org.jspecify.annotations.Nullable;

/**
 * The part of a city file after the classic layout: a signature, the format version and sections of
 * tagged data, as {@code docs/SAVE_FORMAT.md} describes them. Files without it are classic cities
 * and load as before.
 */
final class CityFileSections {

  /** The version this game writes and the newest one it reads. */
  static final int FORMAT_VERSION = 1;

  /** The most bytes the sections may take, so that a file of untrusted size is never read whole. */
  static final int MAX_LENGTH = 65_536;

  private static final byte[] SIGNATURE = "SECTIONS".getBytes(US_ASCII);

  private static final int TAG_LENGTH = 4;

  /** The tag of the section that keeps the scenario being played, read as one int. */
  private static final int SCENARIO_TAG = ByteBuffer.wrap("SCEN".getBytes(US_ASCII)).getInt();

  /** The values of the scenario section: four ints, which newer games may extend. */
  private static final int SCENARIO_LENGTH = 4 * Integer.BYTES;

  private CityFileSections() {}

  /** Checks whether the sections start at the given offset of the content of a file. */
  static boolean startAt(byte[] content, int offset) {
    int end = offset + SIGNATURE.length;
    return end <= content.length
        && Arrays.equals(content, offset, end, SIGNATURE, 0, SIGNATURE.length);
  }

  /** Writes the sections; the chronicle comes last because it pads the file. */
  static void write(DataOutputStream out, CityRecord city, History history, char[]... map)
      throws IOException {
    out.write(SIGNATURE);
    out.writeShort(FORMAT_VERSION);
    BudgetSection.write(out, city.taxYear());
    ScenarioProgress scenario = city.scenario();
    if (scenario != null) {
      writeScenario(out, scenario);
    }
    ModeSection.write(out, city);
    LoanSection.write(out, city);
    GoalSection.write(out, city);
    TrafficHistorySection.write(out, history);
    PowerHistorySection.write(out, city.mode(), history);
    ExtendedTilesSection.write(out, map);
    RunSection.write(out, city);
    ChronicleContent chronicle = city.chronicle();
    if (chronicle != null) {
      ChronicleSection.write(out, chronicle);
    }
  }

  private static void writeScenario(DataOutput out, ScenarioProgress scenario) throws IOException {
    out.writeInt(SCENARIO_TAG);
    out.writeInt(SCENARIO_LENGTH);
    out.writeInt(scenario.scenario().getClassicId());
    out.writeInt(scenario.eventRunning() ? 1 : 0);
    out.writeInt(scenario.eventWeeks());
    out.writeInt(scenario.deadlineWeeks());
  }

  /**
   * Reads the sections that follow the classic layout, if there are any, and returns the city with
   * the values they keep; tile numbers go into the map. Sections this game does not know are
   * skipped: a change that older games must not ignore raises the format version.
   *
   * @throws NewerCityFileException if a newer game wrote the file
   * @throws CityFileFormatException if the sections are damaged
   */
  static CityRecord read(
      DataInputStream in, CityRecord city, History history, char[][] map, IntPredicate knownTile)
      throws IOException {
    TrafficHistorySection.clear(history);
    PowerHistorySection.clear(history);
    if (in.available() == 0) {
      return city;
    }
    require(in, SIGNATURE.length + Short.BYTES);
    byte[] signature = new byte[SIGNATURE.length];
    in.readFully(signature);
    assert Arrays.equals(signature, SIGNATURE) : "CityFileBytes accepts sections only with it";
    int version = in.readUnsignedShort();
    if (version > FORMAT_VERSION) {
      throw new NewerCityFileException(version);
    }
    CityRecord read = city;
    while (in.available() > 0) {
      read = readSection(in, read, history, map, knownTile);
    }
    return read;
  }

  /** Reads the next section into the city, skipping it if this game does not know its tag. */
  private static CityRecord readSection(
      DataInputStream in, CityRecord city, History history, char[][] map, IntPredicate knownTile)
      throws IOException {
    require(in, TAG_LENGTH + Integer.BYTES);
    int tag = in.readInt();
    int length = in.readInt();
    requireWithinFile(in, length);
    if (BudgetSection.hasTag(tag)) {
      return city.withTaxYear(BudgetSection.read(in, length));
    }
    if (tag == SCENARIO_TAG) {
      return city.withScenario(readScenario(in, length));
    }
    if (ModeSection.hasTag(tag)) {
      return ModeSection.read(in, length, city);
    }
    CityRecord played = readPlay(in, tag, length, city);
    if (played != null) {
      return played;
    }
    if (readHistory(in, tag, length, history)) {
      return city;
    }
    if (ExtendedTilesSection.hasTag(tag)) {
      ExtendedTilesSection.apply(ExtendedTilesSection.read(in, length, knownTile), map);
      return city;
    }
    if (ChronicleSection.hasTag(tag)) {
      return city.withChronicle(ChronicleSection.read(in, length));
    }
    in.skipNBytes(length);
    return city;
  }

  /**
   * Reads a section of what the player does with the city, or returns {@code null} for another one.
   */
  private static @Nullable CityRecord readPlay(
      DataInputStream in, int tag, int length, CityRecord city) throws IOException {
    if (LoanSection.hasTag(tag)) {
      return LoanSection.read(in, length, city);
    }
    if (GoalSection.hasTag(tag)) {
      return GoalSection.read(in, length, city);
    }
    return RunSection.hasTag(tag) ? RunSection.read(in, length, city) : null;
  }

  /** Reads the section into the history if it keeps a series of it, and tells whether it does. */
  private static boolean readHistory(DataInputStream in, int tag, int length, History history)
      throws IOException {
    if (TrafficHistorySection.hasTag(tag)) {
      TrafficHistorySection.read(in, length, history);
      return true;
    }
    if (PowerHistorySection.hasTag(tag)) {
      PowerHistorySection.read(in, length, history);
      return true;
    }
    return false;
  }

  /**
   * Reads the scenario section, clamps its counters to the length of the scenario and skips the
   * values that a newer game may have appended. An unknown scenario leaves the city without one,
   * because its rules are not known here.
   */
  private static @Nullable ScenarioProgress readScenario(DataInputStream in, int length)
      throws IOException {
    if (length < SCENARIO_LENGTH) {
      throw new CityFileFormatException("The scenario section of the city file is too short");
    }
    int classicId = in.readInt();
    boolean eventRunning = in.readInt() != 0;
    int eventWeeks = in.readInt();
    int deadlineWeeks = in.readInt();
    in.skipNBytes(length - SCENARIO_LENGTH);
    return Scenario.ofClassicId(classicId)
        .map(scenario ->
            new ScenarioProgress(
                scenario,
                eventRunning,
                Math.clamp(eventWeeks, 0, scenario.getEventWeeks()),
                Math.clamp(deadlineWeeks, 0, scenario.deadlineWeeks())))
        .orElse(null);
  }

  private static void requireWithinFile(DataInputStream in, int length) throws IOException {
    if (length < 0 || length > in.available()) {
      throw new CityFileFormatException("A section is longer than the file");
    }
  }

  private static void require(DataInputStream in, int length) throws IOException {
    if (in.available() < length) {
      throw new CityFileFormatException("The sections of the city file are cut off");
    }
  }
}
