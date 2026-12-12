package micropolisj.playtest;

import java.util.List;
import java.util.Map;

/** A part of the map as rows of characters, explained by the legend. */
record MapSection(int x, int y, int scale, List<String> rows, Map<String, String> legend) {}
