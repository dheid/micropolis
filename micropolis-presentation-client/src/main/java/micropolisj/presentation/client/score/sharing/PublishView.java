package micropolisj.presentation.client.score.sharing;

import java.util.List;
import micropolisj.presentation.client.score.listing.DetailRow;

/**
 * Everything the dialog that publishes a result shows.
 *
 * @param shown what everybody will see
 * @param facts the facts of the run that everybody will see
 * @param alsoSent what is sent besides
 * @param countries the countries to choose from
 * @param country the index of the chosen one
 * @param status what happened and what to do next, empty before anything did
 * @param canPublish whether "Publish" can be pressed, and name and country can still be changed
 * @param settled whether nothing is left to decide, so that only the status matters
 */
public record PublishView(
    List<ShownField> shown,
    List<DetailRow> facts,
    List<AlsoSent> alsoSent,
    List<CountryChoice> countries,
    int country,
    String status,
    boolean canPublish,
    boolean settled) {

  /** Keeps copies of the lists. */
  public PublishView {
    shown = List.copyOf(shown);
    facts = List.copyOf(facts);
    alsoSent = List.copyOf(alsoSent);
    countries = List.copyOf(countries);
  }
}
