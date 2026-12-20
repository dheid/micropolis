package micropolisj.presentation.client.history;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.List;

/** The branches of a city and the one that is being played. */
public final class CityTimeline {

  public static final int MAX_BRANCHES = 3;
  public static final int MAX_YEARS = 20;
  public static final int MAX_DISASTERS = 5;

  /** Disasters that follow within these weeks keep the moment before the first one. */
  public static final int DISASTER_STREAK_WEEKS = 4;

  private final List<Branch> histories = new ArrayList<>();
  private int playing;
  private int nextNumber;

  public CityTimeline() {
    this(List.of(new Branch(0, List.of())), 0);
  }

  /**
   * A timeline as it was kept before.
   *
   * @param playing the place of the branch that is being played
   * @throws IllegalArgumentException if no timeline can hold these branches
   */
  CityTimeline(List<Branch> branches, int playing) {
    checkArgument(!branches.isEmpty() && branches.size() <= MAX_BRANCHES, "too many branches");
    checkArgument(playing >= 0 && playing < branches.size(), "no branch %s", playing);
    checkArgument(
        branches.stream().mapToInt(Branch::number).distinct().count() == branches.size(),
        "two branches with one number");
    histories.addAll(branches);
    this.playing = playing;
    nextNumber = branches.stream().mapToInt(Branch::number).max().orElseThrow() + 1;
  }

  /** A timeline that does not change when this one goes on. */
  CityTimeline copy() {
    return new CityTimeline(branches(), playing);
  }

  /** Whether no moment has been kept. */
  public boolean isEmpty() {
    return histories.stream().allMatch(branch -> branch.moments().isEmpty());
  }

  /** The branches in the order in which they were started. */
  public List<Branch> branches() {
    return List.copyOf(histories);
  }

  public Branch current() {
    return histories.get(playing);
  }

  /**
   * Keeps a moment of the branch that is being played, and forgets the oldest beyond the limits.
   */
  public void record(Moment moment) {
    if (isInStreak(moment)) {
      return;
    }
    histories.set(
        playing,
        current()
            .with(moment)
            .limited(MomentKind.YEAR, MAX_YEARS)
            .limited(MomentKind.BEFORE_DISASTER, MAX_DISASTERS));
  }

  /**
   * Goes back to a moment. The branch that was played keeps the moment it was left at. The city
   * goes on in the branch that was left there, if the moment is that one, and in a new branch
   * otherwise, for which the oldest branch other than the one just left makes room.
   *
   * @param branch the branch that holds the moment
   * @param left the city as it is now
   */
  public void travelTo(Branch branch, Moment moment, Moment left) {
    int source = histories.indexOf(branch);
    checkArgument(source >= 0, "no branch %s", branch.number());
    List<Moment> past = branch.until(moment);
    boolean resumes = moment.kind() == MomentKind.LEFT && source != playing;
    Branch leftBehind = current().with(left);
    histories.set(playing, leftBehind);
    if (resumes) {
      playing = source;
      histories.set(playing, new Branch(branch.number(), past.subList(0, past.size() - 1)));
      return;
    }
    histories.add(new Branch(nextNumber, past));
    nextNumber++;
    playing = histories.size() - 1;
    if (histories.size() > MAX_BRANCHES) {
      Branch oldest =
          histories.stream().filter(each -> !each.equals(leftBehind)).findFirst().orElseThrow();
      histories.remove(oldest);
      playing--;
    }
  }

  /** Forgets a branch that is not being played. */
  public void discard(Branch branch) {
    int place = histories.indexOf(branch);
    checkArgument(place >= 0 && place != playing, "cannot discard branch %s", branch.number());
    histories.remove(place);
    if (place < playing) {
      playing--;
    }
  }

  private boolean isInStreak(Moment moment) {
    Moment last = Iterables.getLast(current().moments(), null);
    return last != null
        && moment.kind() == MomentKind.BEFORE_DISASTER
        && last.kind() == MomentKind.BEFORE_DISASTER
        && moment.cityTime() - last.cityTime() < DISASTER_STREAK_WEEKS;
  }
}
