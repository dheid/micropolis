package micropolisj.presentation.client.score.comparing;

import java.util.List;
import micropolisj.presentation.client.score.listing.DetailRow;

/**
 * The facts of the run of the marked row.
 *
 * @param title whose run it is
 * @param about where the run comes from, a few words each
 * @param rows what is known about it
 */
public record OnlineDetails(String title, List<String> about, List<DetailRow> rows) {

  /** Keeps copies of the lists. */
  public OnlineDetails {
    about = List.copyOf(about);
    rows = List.copyOf(rows);
  }
}
