package micropolisj.presentation.client.score.comparing;

import java.util.List;

/**
 * One choice above an online list.
 *
 * @param filter what is chosen
 * @param label the name of the choice
 * @param options the names of the options
 * @param chosen the index of the chosen option
 */
public record OnlineChoice(OnlineFilter filter, String label, List<String> options, int chosen) {

  /** Keeps a copy of the options. */
  public OnlineChoice {
    options = List.copyOf(options);
  }
}
