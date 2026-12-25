package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

/**
 * A {@code page-<n>.json} of a list.
 *
 * @param entries at most 100 entries, the best first
 */
public record ListPage(
    @JsonProperty(required = true) String path,
    @JsonProperty(required = true) Instant updated,
    @JsonProperty(required = true) List<ListRow> entries)
    implements ListContent {

  /** Keeps a copy of the entries. */
  public ListPage {
    entries = List.copyOf(entries);
  }
}
