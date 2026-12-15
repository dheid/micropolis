package micropolisj.presentation.playtest.answer;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A part of the map as rows of characters, explained by the legend. */
public record MapSection(int x, int y, int scale, List<String> rows, Map<String, String> legend) {
  // Copies the collections, so that an answer does not change after it was made.
  public MapSection {
    rows = List.copyOf(rows);
    legend = Collections.unmodifiableMap(new LinkedHashMap<>(legend));
  }
}
