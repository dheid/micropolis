package micropolisj.presentation.client.tutorial;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/**
 * One thing the player does in a lesson.
 *
 * @param key the start of the keys of its texts
 * @param tool the tool to highlight, or null if the step needs none
 * @param completion holds once the player did it
 * @param recoveries what can go wrong meanwhile; the first one that holds is shown
 */
public record LessonStep(
    String key,
    @Nullable MicropolisTool tool,
    StepCondition completion,
    List<Recovery> recoveries) {

  public LessonStep {
    recoveries = List.copyOf(recoveries);
  }

  public String titleKey() {
    return key + ".title";
  }

  /** The key of what to do and why. */
  public String textKey() {
    return key + ".text";
  }
}
