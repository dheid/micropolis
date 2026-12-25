package micropolisj.presentation.client.score.listing;

import java.util.List;

/**
 * One choice above the list, with only the options that lead to results.
 *
 * @param filter what is chosen
 * @param label the name of the choice
 * @param options the names of the options
 * @param chosen the index of the chosen option
 */
public record HighscoreChoice(ScoreFilter filter, String label, List<String> options, int chosen) {

  /** Keeps a copy of the options. */
  public HighscoreChoice {
    options = List.copyOf(options);
  }
}
