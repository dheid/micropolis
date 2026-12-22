package micropolisj.presentation.client.graph;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.gameplay.statistics.ChronicleEntry;
import micropolisj.presentation.client.chronicle.ChronicleLine;
import micropolisj.presentation.client.chronicle.ChronicleLines;
import micropolisj.presentation.client.text.HousingWording;

/** The lines of the moments of a graph. */
public final class MomentLines {

  private MomentLines() {}

  /** A line for each of the moments, which come oldest first. */
  public static List<MomentLine> newestFirst(List<GraphMoment> moments, HousingWording housing) {
    List<ChronicleLine> lines =
        ChronicleLines.newestFirst(
            moments.stream()
                .map(moment -> new ChronicleEntry(moment.event(), moment.cityTime()))
                .toList(),
            housing);
    List<GraphMoment> newest = moments.reversed();
    return IntStream.range(0, lines.size())
        .mapToObj(index -> new MomentLine(newest.get(index).sort(), lines.get(index)))
        .toList();
  }
}
