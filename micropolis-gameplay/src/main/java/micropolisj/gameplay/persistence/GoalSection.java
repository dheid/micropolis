package micropolisj.gameplay.persistence;

import static java.nio.charset.StandardCharsets.US_ASCII;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import micropolisj.gameplay.goal.CityGoal;
import micropolisj.gameplay.goal.GoalProgress;

/**
 * The section of a city file that keeps the goals the player chose for free play and the progress
 * towards them. A city without goals writes none, so that its file keeps the bytes it always had.
 */
final class GoalSection {

  private static final int TAG = ByteBuffer.wrap("GOAL".getBytes(US_ASCII)).getInt();

  /** The layout of the goals that this game writes and the newest one it reads. */
  private static final int VERSION = 1;

  private static final int VERSION_LENGTH = Integer.BYTES;

  /** The number, the years met, whether it is reached, the peak and whether the city has fallen. */
  private static final int GOAL_LENGTH = 5 * Integer.BYTES;

  private GoalSection() {}

  static boolean hasTag(int tag) {
    return tag == TAG;
  }

  static void write(DataOutput out, CityRecord city) throws IOException {
    List<GoalProgress> goals = city.goals();
    if (goals.isEmpty()) {
      return;
    }
    out.writeInt(TAG);
    out.writeInt(VERSION_LENGTH + goals.size() * GOAL_LENGTH);
    out.writeInt(VERSION);
    for (GoalProgress progress : goals) {
      out.writeInt(progress.goal().getNumber());
      out.writeInt(progress.yearsMet());
      out.writeInt(progress.reached() ? 1 : 0);
      out.writeInt(progress.peakPopulation());
      out.writeInt(progress.fallen() ? 1 : 0);
    }
  }

  /**
   * Reads the goals; those this game does not know and those listed again are dropped, and so are
   * all of them if a newer game wrote them in another layout.
   */
  static CityRecord read(DataInputStream in, int length, CityRecord city) throws IOException {
    if (length < VERSION_LENGTH) {
      throw new CityFileFormatException("The goal section of the city file is too short");
    }
    int version = in.readInt();
    int rest = length - VERSION_LENGTH;
    if (version > VERSION) {
      in.skipNBytes(rest);
      return city;
    }
    if (rest % GOAL_LENGTH != 0) {
      throw new CityFileFormatException("The last goal of the city file is cut off");
    }
    Map<CityGoal, GoalProgress> goals = new EnumMap<>(CityGoal.class);
    for (int read = 0; read < rest; read += GOAL_LENGTH) {
      readGoal(in).ifPresent(progress -> goals.putIfAbsent(progress.goal(), progress));
    }
    return city.withGoals(List.copyOf(goals.values()));
  }

  private static Optional<GoalProgress> readGoal(DataInputStream in) throws IOException {
    int number = in.readInt();
    int yearsMet = in.readInt();
    boolean reached = in.readInt() != 0;
    int peakPopulation = in.readInt();
    boolean fallen = in.readInt() != 0;
    return CityGoal.numbered(number)
        .map(goal -> new GoalProgress(goal, yearsMet, reached, peakPopulation, fallen));
  }
}
