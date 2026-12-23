package micropolisj.presentation.client.tutorial;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;

/**
 * An ordered list of steps.
 *
 * @param key names the lesson, for example to remember that it was finished, and starts the key of
 *     its title
 */
public record Lesson(String key, List<LessonStep> steps) {

  public Lesson {
    checkArgument(!steps.isEmpty(), "lesson %s has no steps", key);
    steps = List.copyOf(steps);
  }

  public String titleKey() {
    return key + ".title";
  }
}
