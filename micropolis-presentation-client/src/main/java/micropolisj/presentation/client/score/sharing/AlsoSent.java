package micropolisj.presentation.client.score.sharing;

import java.util.List;

/**
 * Something that is sent with a result and not published.
 *
 * @param fields the components of the parcel that hold it
 * @param sentence what it is and what it is for
 */
public record AlsoSent(List<String> fields, String sentence) {

  /** Keeps a copy of the fields. */
  public AlsoSent {
    fields = List.copyOf(fields);
  }
}
