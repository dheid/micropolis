package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/**
 * The section of a city file that keeps the run of the city. A city without a run writes none, so
 * that its file keeps the bytes it always had.
 */
final class RunSection {

  private static final int TAG = ByteBuffer.wrap("RUNS".getBytes(US_ASCII)).getInt();

  /** The layout of the run that this game writes and the newest one it reads. */
  private static final int VERSION = 1;

  private static final int VERSION_LENGTH = Integer.BYTES;

  /** The version, six ints, and the id, the seed, the rules and the aids. */
  private static final int HEAD_LENGTH = 6 * Integer.BYTES + 4 * Long.BYTES;

  /** The population and the rating. */
  private static final int YEAR_LENGTH = 2 * Integer.BYTES;

  private RunSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, CityRecord city) throws IOException {
    RunState run = city.run();
    if (run == null) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(HEAD_LENGTH + run.years().size() * YEAR_LENGTH);
    out.writeInt(VERSION);
    out.writeLong(run.id());
    out.writeInt(run.start().getNumber());
    out.writeLong(run.seed());
    out.writeInt(run.startWeek());
    out.writeInt(run.level());
    out.writeInt(run.mode().getCode());
    out.writeLong(ModeSection.toBits(run.rules()));
    out.writeLong(RunAid.bitsOf(run.aids()) | run.laterAids());
    out.writeInt(run.years().size());
    for (RunYear year : run.years()) {
      out.writeInt(year.population());
      out.writeInt(year.rating());
    }
  }

  /**
   * Reads the run and clamps its numbers. A run that a newer game wrote in another layout, or with
   * a start or a mode that this game does not know, is dropped.
   *
   * @throws CityFileFormatException if the section is shorter than what it says it holds
   */
  static CityRecord read(DataInputStream in, int length, CityRecord city) throws IOException {
    requireLength(length, VERSION_LENGTH);
    if (in.readInt() > VERSION) {
      in.skipNBytes(length - VERSION_LENGTH);
      return city;
    }
    requireLength(length, HEAD_LENGTH);
    long id = in.readLong();
    Optional<RunStart> start = start(in.readInt());
    long seed = in.readLong();
    int startWeek = Math.max(0, in.readInt());
    int level = Math.clamp(in.readInt(), GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    Optional<GameMode> mode = mode(in.readInt());
    Set<CityRule> rules = ModeSection.ofBits(in.readLong());
    long aidBits = in.readLong();
    List<RunYear> years = readYears(in, length - HEAD_LENGTH);
    if (start.isEmpty() || mode.isEmpty()) {
      return city;
    }
    Set<RunAid> aids = aids(aidBits);
    return city.withRun(
        new RunState(
            id,
            start.get(),
            seed,
            startWeek,
            level,
            mode.get(),
            rules,
            years,
            aids,
            aidBits & ~RunAid.bitsOf(aids)));
  }

  /** Reads the number of years and the years, and skips what follows the ones it keeps. */
  private static List<RunYear> readYears(DataInputStream in, int rest) throws IOException {
    int count = Math.max(0, in.readInt());
    requireLength(rest / YEAR_LENGTH, count);
    List<RunYear> years = new ArrayList<>();
    for (int i = 0; i < Math.min(count, RunState.MAX_YEARS); i++) {
      years.add(readYear(in));
    }
    in.skipNBytes(rest - (long) years.size() * YEAR_LENGTH);
    return years;
  }

  private static RunYear readYear(DataInputStream in) throws IOException {
    int population = Math.max(0, in.readInt());
    return new RunYear(population, Math.clamp(in.readInt(), 0, RunYear.MAX_RATING));
  }

  private static void requireLength(int length, int needed) throws CityFileFormatException {
    if (length < needed) {
      throw new CityFileFormatException("The run section of the city file is too short");
    }
  }

  private static Optional<RunStart> start(int number) {
    return Arrays.stream(RunStart.values())
        .filter(start -> start.getNumber() == number)
        .findFirst();
  }

  private static Optional<GameMode> mode(int code) {
    return Arrays.stream(GameMode.values()).filter(mode -> mode.getCode() == code).findFirst();
  }

  private static Set<RunAid> aids(long bits) {
    Set<RunAid> aids = EnumSet.allOf(RunAid.class);
    aids.removeIf(aid -> (bits & aid.bit()) == 0);
    return aids;
  }
}
