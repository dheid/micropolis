package micropolisj.gameplay.goal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * The goals the player chose for a city, with the progress towards each. A city has none until the
 * player chooses one, and a goal changes nothing in the simulation.
 */
public final class ChosenGoals implements Checkpointed {

  /** What a reading cursor ignores. */
  private static final GoalProgress NOTHING = GoalProgress.begin(CityGoal.BIG_CITY);

  private final Map<CityGoal, GoalProgress> chosen = new EnumMap<>(CityGoal.class);

  private final List<Runnable> listeners = new ArrayList<>();

  /** Chooses the goal, which starts without progress; a goal that is chosen already stays. */
  public void choose(CityGoal goal) {
    if (chosen.putIfAbsent(goal, GoalProgress.begin(goal)) == null) {
      changed();
    }
  }

  /** Drops the goal and forgets its progress. */
  public void drop(CityGoal goal) {
    if (chosen.remove(goal) != null) {
      changed();
    }
  }

  /** The progress of the chosen goals, in the order of {@link CityGoal}. */
  public List<GoalProgress> progress() {
    return List.copyOf(chosen.values());
  }

  /** Adds a year to the progress of every chosen goal and returns those reached in this year. */
  public List<CityGoal> judge(CityYear year) {
    List<GoalProgress> before = progress();
    List<CityGoal> reachedBefore = reached();
    chosen.replaceAll((goal, progress) -> progress.after(year));
    if (!before.equals(progress())) {
      changed();
    }
    return reached().stream().filter(goal -> !reachedBefore.contains(goal)).toList();
  }

  /** Takes over the goals of a loaded city; a goal listed again does not count. */
  public void restore(Collection<GoalProgress> loaded) {
    chosen.clear();
    loaded.forEach(progress -> chosen.putIfAbsent(progress.goal(), progress));
  }

  /** Drops all goals, as a city that is new or was loaded without any starts. */
  public void clear() {
    restore(List.of());
  }

  @Override
  public void sync(StateCursor state) {
    List<GoalProgress> written = progress();
    int count = state.syncCount(written.size());
    List<GoalProgress> synced = new ArrayList<>();
    for (int place = 0; place < count; place++) {
      GoalProgress.sync(state, state.isReading() ? NOTHING : written.get(place))
          .ifPresent(synced::add);
    }
    restore(synced);
  }

  /**
   * Calls the listener whenever a goal is chosen or dropped and whenever the progress of one
   * changes; the result stops that. A city that is loaded reports its evaluation instead.
   */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void changed() {
    List.copyOf(listeners).forEach(Runnable::run);
  }

  private List<CityGoal> reached() {
    return chosen.values().stream().filter(GoalProgress::reached).map(GoalProgress::goal).toList();
  }
}
