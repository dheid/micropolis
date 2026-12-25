package micropolisj.presentation.client.score.online;

import java.time.Instant;
import java.util.List;

/**
 * A {@code page-<n>.json} of a list.
 *
 * @param entries at most 100 entries, the best first
 */
public record ListPage(String path, Instant updated, List<ListRow> entries) implements ListContent {

  /** Keeps a copy of the entries. */
  public ListPage {
    entries = List.copyOf(entries);
  }
}
