package micropolisj.presentation.playtest.sweep;

import java.util.List;
import java.util.stream.Stream;
import micropolisj.presentation.playtest.forecast.Outlook;
import org.jspecify.annotations.Nullable;

/**
 * The last line of a sweep: the spread of the outlooks of one script or, under another name, of the
 * differences between two, and the number of seeds it counts. Without any seed to count there is no
 * spread.
 */
public record SweepSummary(
    @Nullable OutlookSpread summary, @Nullable OutlookSpread difference, int seeds) {

  /** Summarizes the lines of one script. */
  public static SweepSummary ofOutlooks(List<SweepLine> lines) {
    List<Outlook> outlooks =
        lines.stream().flatMap(line -> Stream.ofNullable(line.outlook())).toList();
    return new SweepSummary(spread(outlooks), null, outlooks.size());
  }

  /** Summarizes the lines of a comparison. */
  public static SweepSummary ofDifferences(List<SweepLine> lines) {
    List<Outlook> differences =
        lines.stream().flatMap(line -> Stream.ofNullable(line.difference())).toList();
    return new SweepSummary(null, spread(differences), differences.size());
  }

  private static @Nullable OutlookSpread spread(List<Outlook> values) {
    return values.isEmpty() ? null : OutlookSpread.over(values);
  }
}
