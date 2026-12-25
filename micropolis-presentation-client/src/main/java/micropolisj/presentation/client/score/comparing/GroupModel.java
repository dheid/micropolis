package micropolisj.presentation.client.score.comparing;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.profile.GroupMembership;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/**
 * Starts, joins and leaves the group of friends of the player, none of which sends anything. Only
 * the thread of the user interface may use it.
 */
@RequiredArgsConstructor
public final class GroupModel {

  private final GroupMembership profile;

  private final Supplier<GroupCode> newCodes;

  /** Lets the view of the lists offer the list of the group or drop it. */
  private final Runnable membershipChanged;

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

  private @Nullable String problem;

  private boolean leaving;

  /** What the dialog shows. */
  public GroupView view() {
    return new GroupView(
        profile.group().map(GroupCode::written), Optional.ofNullable(problem), leaving);
  }

  /** Makes a new code and joins its group. */
  public void start() {
    enter(newCodes.get());
  }

  /** Joins the group of a typed or pasted code, or says why that is none. */
  public void join(String typed) {
    Optional<GroupCode> code = GroupCode.read(typed);
    if (code.isPresent()) {
      enter(code.orElseThrow());
    } else {
      String reason = GroupCode.isComplete(typed) ? "TYPO" : "LENGTH";
      problem = GuiStrings.STRINGS.getString("highscore.group.problem." + reason);
      changed();
    }
  }

  /** Asks the player whether they mean it, as the game forgets the code. */
  public void askToLeave() {
    leaving = true;
    changed();
  }

  /** Forgets the code of the group. */
  public void leave() {
    profile.leaveGroup();
    reset();
    membershipChanged.run();
  }

  /** Drops the question and the problem, as the player stays or the dialog opens anew. */
  public void reset() {
    leaving = false;
    problem = null;
    changed();
  }

  /** Calls the listener after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void enter(GroupCode code) {
    profile.joinGroup(code);
    reset();
    membershipChanged.run();
  }

  private void changed() {
    listeners.forEach(Runnable::run);
  }
}
