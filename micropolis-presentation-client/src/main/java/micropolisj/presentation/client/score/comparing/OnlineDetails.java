package micropolisj.presentation.client.score.comparing;

import java.util.List;
import micropolisj.presentation.client.score.listing.DetailRow;

/**
 * The facts of the run of the marked row.
 *
 * @param title whose run it is
 * @param rows what is known about it
 */
public record OnlineDetails(String title, List<DetailRow> rows) {

  /** Keeps a copy of the rows. */
  public OnlineDetails {
    rows = List.copyOf(rows);
  }
}
