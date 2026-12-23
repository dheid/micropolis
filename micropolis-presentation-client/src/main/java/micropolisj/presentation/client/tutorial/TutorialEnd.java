package micropolisj.presentation.client.tutorial;

import java.util.Optional;

/** The lesson that is over, and why. */
public record TutorialEnd(Lesson lesson, EndReason reason) {

  /** The key of the sentence about it; none for a player who ended the lesson, who knows. */
  public Optional<String> textKey() {
    return switch (reason) {
      case FINISHED -> Optional.of("tutorial.end.finished");
      case CITY_REPLACED -> Optional.of("tutorial.end.city_replaced");
      case MODERN_RULES_LEFT -> Optional.of("tutorial.end.modern_rules_left");
      case STOPPED -> Optional.empty();
    };
  }
}
