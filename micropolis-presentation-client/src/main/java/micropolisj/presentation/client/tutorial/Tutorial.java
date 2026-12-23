package micropolisj.presentation.client.tutorial;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CityListener;
import org.jspecify.annotations.Nullable;

/**
 * The guided tutorial, whatever draws it: the running lesson, if any, its current step and why the
 * last one ended. It only observes the city, which it lets go when the lesson ends. Without a
 * running lesson everything but {@link #start} does nothing. Call it on the UI thread only, like
 * the views that listen to it.
 */
public final class Tutorial {
  // views may leave while they are told
  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
  private final CityListener events = new LessonEvents(this::cityChanged, this::optionsChanged);

  private @Nullable LessonRun run;
  private @Nullable LessonCity city;
  private @Nullable ShownStep step;
  private @Nullable TutorialEnd end;

  /** The current step, empty while no lesson runs. */
  public Optional<ShownStep> getStep() {
    return Optional.ofNullable(step);
  }

  /** The map of the city of the running lesson, empty while no lesson runs. */
  Optional<TileView> getTiles() {
    return Optional.ofNullable(city).map(LessonCity::tiles);
  }

  /** How the last lesson ended, until the next one starts or the player has read it. */
  public Optional<TutorialEnd> getEnd() {
    return Optional.ofNullable(end);
  }

  /**
   * Starts a lesson in a city, after stopping the running one.
   *
   * @param next a city in the modern mode with all its rules, which the texts are about
   */
  public void start(Lesson lesson, LessonCity next) {
    checkArgument(next.hasAllModernRules(), "lesson %s needs all modern rules", lesson.key());
    stop();
    end = null;
    city = next;
    run = new LessonRun(lesson, new LiveReadings(next));
    next.events().subscribe(events);
    cityChanged();
  }

  /** Moves through the lesson; it is finished when the player goes on after the last step. */
  public void move(LessonMove move) {
    if (run == null) {
      return;
    }
    run.move(move);
    if (run.isOver()) {
      finish(EndReason.FINISHED);
    } else {
      cityChanged();
    }
  }

  /** Ends the lesson because the player wants to. */
  public void stop() {
    finish(EndReason.STOPPED);
  }

  /** Ends the lesson because another city is played. */
  public void cityReplaced() {
    finish(EndReason.CITY_REPLACED);
  }

  /**
   * Looks at the city again. Call it after the player changed the city: built with a tool, took a
   * stroke back, applied it again or borrowed money. The census calls it by itself.
   */
  public void cityChanged() {
    if (run == null) {
      return;
    }
    run.check();
    ShownStep now = run.shown();
    if (!now.equals(step)) {
      step = now;
      listeners.forEach(Runnable::run);
    }
  }

  /** Remembers what the player did in the window; may be called for every movement of the map. */
  public void playerDid(PlayerAction action) {
    if (run != null && !run.getReadings().hasDone(action)) {
      run.getReadings().remember(action);
      cityChanged();
    }
  }

  /** Forgets how the last lesson ended, because the player has read it. */
  public void closeEnd() {
    end = null;
    listeners.forEach(Runnable::run);
  }

  /** Has {@code listener} called whenever the step or the end changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void optionsChanged() {
    if (city != null && !city.hasAllModernRules()) {
      finish(EndReason.MODERN_RULES_LEFT);
    }
  }

  private void finish(EndReason reason) {
    if (run != null && city != null) {
      city.events().unsubscribe(events);
      end = new TutorialEnd(run.getLesson(), reason);
      run = null;
      city = null;
      step = null;
      listeners.forEach(Runnable::run);
    }
  }
}
