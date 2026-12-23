package micropolisj.presentation.client.tutorial;

import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The way of the player through a lesson: the current step and those completed so far. */
@RequiredArgsConstructor
final class LessonRun {
  @Getter private final Lesson lesson;
  @Getter private final LiveReadings readings;

  /** The places of the completed steps; one stays completed, whatever happens to the city. */
  private final Set<Integer> completed = new HashSet<>();

  private int current;

  void move(LessonMove move) {
    switch (move) {
      case NEXT -> {
        if (completed.contains(current)) {
          current++;
        }
      }
      case SKIP -> current++;
      case BACK -> current = Math.max(0, current - 1);
      case RESTART -> {
        current = 0;
        completed.clear();
        readings.forgetActions();
      }
    }
  }

  /** Whether the player went on after the last step. */
  boolean isOver() {
    return current == lesson.steps().size();
  }

  /** Completes the current step if its condition holds. */
  void check() {
    if (!completed.contains(current) && step().completion().holds(readings)) {
      completed.add(current);
    }
  }

  /** The current step, with what is missing as long as it is open. */
  ShownStep shown() {
    boolean done = completed.contains(current);
    String missing =
        step().recoveries().stream()
            .filter(recovery -> !done && recovery.condition().holds(readings))
            .map(Recovery::textKey)
            .findFirst()
            .orElse(null);
    return new ShownStep(lesson, current + 1, done, missing);
  }

  private LessonStep step() {
    return lesson.steps().get(current);
  }
}
