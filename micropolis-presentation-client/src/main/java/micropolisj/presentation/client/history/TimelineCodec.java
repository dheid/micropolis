package micropolisj.presentation.client.history;

import com.google.common.base.Enums;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.checkpoint.CheckpointCodec;
import micropolisj.gameplay.persistence.CityFileFormatException;

/**
 * The content of a timeline: every moment once, then the branches as the places of their moments,
 * so that a shared past takes no more room than one branch.
 */
final class TimelineCodec {

  /** The years, the disasters and the moment a branch was left at. */
  private static final int MAX_BRANCH_LENGTH =
      CityTimeline.MAX_YEARS + CityTimeline.MAX_DISASTERS + 1;

  private static final int MAX_MOMENTS = CityTimeline.MAX_BRANCHES * MAX_BRANCH_LENGTH;

  private TimelineCodec() {}

  static void write(CityTimeline timeline, DataOutput out) throws IOException {
    List<Moment> moments =
        timeline.branches().stream()
            .flatMap(branch -> branch.moments().stream())
            .distinct()
            .toList();
    out.writeInt(moments.size());
    for (Moment moment : moments) {
      out.writeUTF(moment.kind().name());
      out.writeInt(moment.cityTime());
      out.writeInt(moment.population());
      CheckpointCodec.write(moment.checkpoint(), out);
    }
    out.writeInt(timeline.branches().size());
    out.writeInt(timeline.branches().indexOf(timeline.current()));
    for (Branch branch : timeline.branches()) {
      out.writeInt(branch.number());
      out.writeInt(branch.moments().size());
      for (Moment moment : branch.moments()) {
        out.writeInt(moments.indexOf(moment));
      }
    }
  }

  static CityTimeline read(DataInput in, CheckpointReading checkpoints) throws IOException {
    List<Moment> moments = new ArrayList<>();
    for (int left = within(in.readInt(), MAX_MOMENTS); left > 0; left--) {
      moments.add(moment(in, checkpoints));
    }
    int count = within(in.readInt(), CityTimeline.MAX_BRANCHES);
    int playing = in.readInt();
    List<Branch> branches = new ArrayList<>();
    for (int left = count; left > 0; left--) {
      branches.add(branch(in, moments));
    }
    try {
      return new CityTimeline(branches, playing);
    } catch (IllegalArgumentException e) {
      throw new CityFileFormatException("The branches of the timeline are damaged", e);
    }
  }

  private static Moment moment(DataInput in, CheckpointReading checkpoints) throws IOException {
    String name = in.readUTF();
    MomentKind kind =
        Enums.getIfPresent(MomentKind.class, name)
            .toJavaUtil()
            .orElseThrow(() -> new CityFileFormatException("Unknown kind of moment: " + name));
    return new Moment(kind, in.readInt(), in.readInt(), checkpoints.read(in));
  }

  private static Branch branch(DataInput in, List<Moment> moments) throws IOException {
    int number = in.readInt();
    List<Moment> past = new ArrayList<>();
    for (int left = within(in.readInt(), MAX_BRANCH_LENGTH); left > 0; left--) {
      past.add(moments.get(within(in.readInt(), moments.size() - 1)));
    }
    return new Branch(number, past);
  }

  private static int within(int value, int limit) throws CityFileFormatException {
    if (value < 0 || value > limit) {
      throw new CityFileFormatException("No timeline holds " + value);
    }
    return value;
  }
}
