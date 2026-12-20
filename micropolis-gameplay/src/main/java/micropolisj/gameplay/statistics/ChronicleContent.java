package micropolisj.gameplay.statistics;

import java.util.List;
import java.util.Set;

/**
 * Everything a chronicle keeps, as a city file stores it.
 *
 * @param entries the moments, oldest first
 * @param past the unique moments that happened before the chronicle was kept, so that they are not
 *     recorded as new ones
 * @param inDeficit whether the budget lost money and has not made a surplus since
 */
public record ChronicleContent(
    List<ChronicleEntry> entries, Set<ChronicleEvent> past, boolean inDeficit) {

  /** The content of a city with no history. */
  public static final ChronicleContent EMPTY =
      new ChronicleContent(List.of(), Set.of(), /* inDeficit= */ false);

  public ChronicleContent {
    entries = List.copyOf(entries);
    past = Set.copyOf(past);
  }
}
