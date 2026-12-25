package micropolisj.presentation.client.score.comparing;

import java.util.List;
import java.util.Optional;

/**
 * Everything the view of the online lists shows at one moment.
 *
 * @param on whether the player allows loading them; if not, only the invitation is shown
 * @param choices the choices above the list
 * @param country the choice of a country, while the list of a country is chosen
 * @param aidsNote why the list is not that of the results with aids, after the local view showed
 *     one
 * @param summary where the own result stands, or how many entries there are
 * @param status how old the list is, and why it is missing or old
 * @param valueHeading the heading of the values, which are points or times
 * @param rows the rows of the list
 * @param selected the index of the marked row
 * @param details the facts of the marked row, empty without rows
 */
public record OnlineView(
    boolean on,
    List<OnlineChoice> choices,
    Optional<CountryChosen> country,
    Optional<String> aidsNote,
    List<String> summary,
    List<String> status,
    String valueHeading,
    List<OnlineRowText> rows,
    int selected,
    Optional<OnlineDetails> details) {

  /** Keeps copies of the lists. */
  public OnlineView {
    choices = List.copyOf(choices);
    summary = List.copyOf(summary);
    status = List.copyOf(status);
    rows = List.copyOf(rows);
  }
}
