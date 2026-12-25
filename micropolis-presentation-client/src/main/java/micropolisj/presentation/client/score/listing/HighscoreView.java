package micropolisj.presentation.client.score.listing;

import java.util.List;
import java.util.Optional;

/**
 * Everything the window shows at one moment.
 *
 * @param reading whether the list is still being read, so that nothing is known yet
 * @param choices the choices above the list, none without results
 * @param valueHeading the heading of the values, which are points or times
 * @param rows the results of the chosen board, the best first
 * @param selected the index of the marked row
 * @param standing the sentences about the marked row
 * @param note why the city being played enters no list, if it does not
 * @param details the story of the marked result, empty without results
 * @param questionsAnswered how often the player has answered a question about a result, whether to
 *     remove or to publish it, after which the list takes the focus again
 * @param online what the online lists say about the marked result, empty without an online part
 */
public record HighscoreView(
    boolean reading,
    List<HighscoreChoice> choices,
    String valueHeading,
    List<HighscoreRow> rows,
    int selected,
    List<String> standing,
    Optional<String> note,
    Optional<ResultDetails> details,
    int questionsAnswered,
    Optional<OnlineNote> online) {

  /** Keeps copies of the lists. */
  public HighscoreView {
    choices = List.copyOf(choices);
    rows = List.copyOf(rows);
    standing = List.copyOf(standing);
  }
}
