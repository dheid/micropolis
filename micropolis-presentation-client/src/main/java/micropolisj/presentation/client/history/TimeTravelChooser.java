package micropolisj.presentation.client.history;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

/** Shows the moments of a city and lets the player pick one. */
@FunctionalInterface
public interface TimeTravelChooser {

  /** The place of the chosen entry of the view, or empty if the player changes nothing. */
  CompletionStage<Optional<Integer>> choose(TimeTravelView view);
}
