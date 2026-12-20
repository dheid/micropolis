package micropolisj.presentation.client.history;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

/** Shows the moments of a city and lets the player pick one. */
@FunctionalInterface
public interface TimeTravelChooser {

  /** What the player asks for, or empty if the player changes nothing. */
  CompletionStage<Optional<TimeTravelChoice>> choose(TimeTravelView view);
}
