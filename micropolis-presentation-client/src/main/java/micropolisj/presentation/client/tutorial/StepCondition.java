package micropolisj.presentation.client.tutorial;

/** Something that holds in a city or not; it only reads and draws no random number. */
@FunctionalInterface
public interface StepCondition {

  boolean holds(LessonReadings city);

  /** The opposite, for example that a power plant is missing. */
  default StepCondition negate() {
    return city -> !holds(city);
  }
}
