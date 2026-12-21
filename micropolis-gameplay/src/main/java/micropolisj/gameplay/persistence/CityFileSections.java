package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.scenario.ScenarioProgress;
import micropolisj.gameplay.statistics.ChronicleContent;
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

  /** The tag of the section that keeps the running tax year of the budget, read as one int. */
  private static final int BUDGET_TAG = ByteBuffer.wrap("BDGT".getBytes(US_ASCII)).getInt();

  /** The values of the budget section: nine ints, which newer games may extend. */
  private static final int BUDGET_LENGTH = 9 * Integer.BYTES;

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

  static void write(DataOutputStream out, CityRecord city) throws IOException {
    out.write(SIGNATURE);
    out.writeShort(FORMAT_VERSION);
    writeBudget(out, city.taxYear());
    ScenarioProgress scenario = city.scenario();
    if (scenario != null) {
      writeScenario(out, scenario);
    }
    ModeSection.write(out, city);
    LoanSection.write(out, city);
    ChronicleContent chronicle = city.chronicle();
    if (chronicle != null) {
      ChronicleSection.write(out, chronicle);
    }
  }

  private static void writeBudget(DataOutput out, TaxYear year) throws IOException {
    out.writeInt(BUDGET_TAG);
    out.writeInt(BUDGET_LENGTH);
    out.writeInt(year.taxFund());
    out.writeInt(year.roadFundEscrow());
    out.writeInt(year.fireFundEscrow());
    out.writeInt(year.policeFundEscrow());
    out.writeInt(year.cashFlow());
    out.writeInt(year.taxEffect());
    out.writeInt(year.roadEffect());
    out.writeInt(year.policeEffect());
    out.writeInt(year.fireEffect());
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
   * the values they keep. Sections this game does not know are skipped: a change that older games
   * must not ignore raises the format version.
   *
   * @throws NewerCityFileException if a newer game wrote the file
   * @throws CityFileFormatException if the sections are damaged
   */
  static CityRecord read(DataInputStream in, CityRecord city) throws IOException {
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
      read = readSection(in, read);
    }
    return read;
  }

  /** Reads the next section into the city, skipping it if this game does not know its tag. */
  private static CityRecord readSection(DataInputStream in, CityRecord city) throws IOException {
    require(in, TAG_LENGTH + Integer.BYTES);
    int tag = in.readInt();
    int length = in.readInt();
    if (length < 0 || length > in.available()) {
      throw new CityFileFormatException("A section is longer than the file");
    }
    if (tag == BUDGET_TAG) {
      return city.withTaxYear(readBudget(in, length));
    }
    if (tag == SCENARIO_TAG) {
      return city.withScenario(readScenario(in, length));
    }
    if (ModeSection.hasTag(tag)) {
      return ModeSection.read(in, length, city);
    }
    if (LoanSection.hasTag(tag)) {
      return LoanSection.read(in, length, city);
    }
    if (ChronicleSection.hasTag(tag)) {
      return city.withChronicle(ChronicleSection.read(in, length));
    }
    in.skipNBytes(length);
    return city;
  }

  /** Reads the budget section and skips the values that a newer game may have appended. */
  private static TaxYear readBudget(DataInputStream in, int length) throws IOException {
    if (length < BUDGET_LENGTH) {
      throw new CityFileFormatException("The budget section of the city file is too short");
    }
    TaxYear year =
        new TaxYear(
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt(),
            in.readInt());
    in.skipNBytes(length - BUDGET_LENGTH);
    return year;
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

  private static void require(DataInputStream in, int length) throws IOException {
    if (in.available() < length) {
      throw new CityFileFormatException("The sections of the city file are cut off");
    }
  }
}
