package micropolisj.presentation.playtest.answer;

import java.util.List;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import org.jspecify.annotations.Nullable;

/** Describes the run of a city in words and quantities. */
final class RunReports {

  private RunReports() {}

  /** The run of the city, null for a city without one. */
  static @Nullable RunReport reportOf(ReportedCity city) {
    return city.run().get().map(RunReports::describe).orElse(null);
  }

  private static RunReport describe(RunState run) {
    List<RunYear> years = run.years();
    long points = years.isEmpty() ? 0 : years.getLast().points();
    return new RunReport(years.size(), points, run.aids().stream().map(RunAid::name).toList());
  }
}
