package micropolisj.presentation.client.score.sector;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.SetMultimap;
import com.google.common.primitives.Ints;
import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.bestcity.BestCityRow;
import micropolisj.presentation.client.bestcity.Lead;
import micropolisj.presentation.client.bestcity.RowText;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.keeping.WatchedRun;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/**
 * Watches the run being played against the best cities of its kind, in the modern mode: it keeps
 * the row of the evaluation up to date and writes a line into the messages when a sector of five
 * years sets a record. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class BestCityWatch implements Consumer<WatchedRun> {

  /**
   * Hands the list of the results to a task once its file is read, so that following a city never
   * waits for the file; until then there is no row and no line.
   */
  private final Consumer<Consumer<LocalScores>> whenRead;

  private final MessageLog messages;
  private final BestCityRow row;

  /** The last years of the sectors that have been told, by run, so that none is told twice. */
  private final SetMultimap<Long, Integer> told = HashMultimap.create();

  private final CityListener listener = new YearListener(this::look);

  private @Nullable WatchedRun watched;

  /** The run as it was when the watch last looked. */
  private @Nullable RunState seen;

  /** The list of the results, once it is read. */
  private @Nullable LocalScores known;

  /** Watches this city instead of the one before; what it has reached already is not told. */
  @Override
  public void accept(WatchedRun city) {
    if (watched != null) {
      watched.events().unsubscribe(listener);
    }
    watched = city;
    seen = city.run().get().orElse(null);
    city.events().subscribe(listener);
    showLead(city, seen);
    whenRead.accept(list -> arrived(city, list));
  }

  private void arrived(WatchedRun asked, LocalScores list) {
    // the answer for a city that is not followed any more says nothing
    if (asked.equals(watched)) {
      known = list;
      showLead(asked, seen);
    }
  }

  private void look() {
    if (watched == null) {
      return;
    }
    RunState before = seen;
    seen = watched.run().get().orElse(null);
    // a year that the city just played; a loaded file may bring many at once
    if (before != null
        && seen != null
        && before.id() == seen.id()
        && seen.years().size() == before.years().size() + 1
        && seen.years().size() % Sectors.YEARS == 0) {
      judge(watched, seen);
    }
    showLead(watched, seen);
  }

  private void judge(WatchedRun city, RunState run) {
    int endYear = run.years().size();
    if (row.isOn()
        && city.mode().get() == GameMode.MODERN
        && Sectors.isNewRecord(points(run), rivals(city, run), endYear)
        && told.put(run.id(), endYear)) {
      messages.explain(null, () -> recordLine(endYear), null);
    }
  }

  private void showLead(WatchedRun city, @Nullable RunState run) {
    if (run == null || city.mode().get() != GameMode.MODERN) {
      row.show(Optional.empty());
      return;
    }
    Optional<RowText> target =
        known == null ? Optional.empty() : OpenTarget.row(known, run, city.week().getAsInt());
    if (target.isPresent()) {
      row.show(target);
    } else {
      row.show(Lead.over(points(run), rivals(city, run)));
    }
  }

  private List<List<Integer>> rivals(WatchedRun city, RunState run) {
    Optional<String> scenario = city.scenario().get().map(Scenario::getKey);
    return known == null ? List.of() : RivalCourses.among(known, run, scenario);
  }

  private static List<Integer> points(RunState run) {
    return run.years().stream().map(year -> Ints.saturatedCast(year.points())).toList();
  }

  private static String recordLine(int endYear) {
    return MessageFormat.format(
        GuiStrings.STRINGS.getString("highscore.sector_record"),
        endYear - Sectors.YEARS + 1,
        endYear);
  }
}
