package micropolisj.presentation.client.tutorial;

import org.jspecify.annotations.Nullable;

/**
 * The current step of a lesson as a front end shows it.
 *
 * @param number the place of the step in the lesson, from 1 on
 * @param completed whether the player did it; it stays so, whatever happens in the city later
 * @param recoveryKey the key of the text that says what is missing, or null if nothing is
 */
public record ShownStep(
    Lesson lesson, int number, boolean completed, @Nullable String recoveryKey) {

  /** Where the player goes on to: past an open step only by skipping it. */
  public LessonMove forward() {
    return completed ? LessonMove.NEXT : LessonMove.SKIP;
  }

  /** Whether there is a step before this one. */
  public boolean canGoBack() {
    return number > 1;
  }

  public LessonStep step() {
    return lesson.steps().get(number - 1);
  }

  /** How many steps the lesson has. */
  public int total() {
    return lesson.steps().size();
  }

  /** The key of the text to show now: what is missing, or else what to do. */
  public String textKey() {
    return recoveryKey == null ? step().textKey() : recoveryKey;
  }
}
