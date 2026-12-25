package micropolisj.presentation.client.score.keeping;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.primitives.Ints;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.score.RunOrigin;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.weekly.WeeklyRuns;
import org.jspecify.annotations.Nullable;

/**
 * Watches the city being played and puts what its run reaches into the list: the points after 10,
 * 25 and 50 years, the weeks to a population and the points of a won scenario. A run on the map of
 * a week gives only its points after ten years, on the board of that week. Only what happens while
 * it watches counts, so that loading a city enters nothing again.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ScoreKeeper implements CityListener {

  private static final Set<ScoreCategory> YEAR_MARKS =
      Sets.immutableEnumSet(
          ScoreCategory.AFTER_10_YEARS, ScoreCategory.AFTER_25_YEARS, ScoreCategory.AFTER_50_YEARS);

  /** A run on the map of a week ends for its board after ten years. */
  private static final Set<ScoreCategory> WEEKLY_MARKS =
      Sets.immutableEnumSet(ScoreCategory.WEEKLY);

  private static final Map<MicropolisMessage, ScoreCategory> RACES =
      ImmutableMap.of(
          MicropolisMessage.POP_10K_REACHED, ScoreCategory.RACE_TO_10_000,
          MicropolisMessage.POP_50K_REACHED, ScoreCategory.RACE_TO_50_000,
          MicropolisMessage.POP_100K_REACHED, ScoreCategory.RACE_TO_100_000);

  private final ScoreList scores;

  /** Dates the results. */
  private final Clock clock;

  /** Hears of each result that entered the list. */
  private final Consumer<EnteredResult> listener;

  /** Hears of each city that is followed, after the keeper, so that it sees what was entered. */
  private final Consumer<WatchedRun> alsoFollows;

  private @Nullable WatchedRun watched;

  /** The run as it was when the keeper last looked. */
  private @Nullable RunState seen;

  /** A keeper that alone watches the cities. */
  public ScoreKeeper(ScoreList scores, Clock clock, Consumer<EnteredResult> listener) {
    this(scores, clock, listener, city -> {});
  }

  /** Watches this city instead of the one before. */
  public void follow(WatchedRun city) {
    if (watched != null) {
      watched.events().unsubscribe(this);
    }
    watched = city;
    seen = city.run().get().orElse(null);
    city.events().subscribe(this);
    alsoFollows.accept(city);
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (watched == null) {
      return;
    }
    WatchedRun city = watched;
    Optional<RunState> run = city.run().get();
    ScoreCategory race = RACES.get(message);
    if (race != null) {
      run.filter(ScoreKeeper::isOnAnOrdinaryMap)
          .ifPresent(state -> {
            int weeks = Math.max(0, city.week().getAsInt() - state.startWeek());
            enter(state, race, "", weeks, state.years());
          });
    } else if (message == MicropolisMessage.SCENARIO_WON) {
      Optional<Scenario> scenario = city.scenario().get();
      run.filter(state -> state.start() == RunStart.SCENARIO && scenario.isPresent())
          .ifPresent(state ->
              enter(
                  state,
                  ScoreCategory.SCENARIO,
                  scenario.orElseThrow().getKey(),
                  Ints.saturatedCast(city.points().getAsLong()),
                  state.years()));
    }
  }

  // a year closes right after the evaluation, so the next census or demand shows it at the latest
  @Override
  public void evaluationChanged() {
    lookAtYears();
  }

  @Override
  public void censusChanged() {
    lookAtYears();
  }

  @Override
  public void demandChanged() {
    lookAtYears();
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no result makes a sound
  }

  @Override
  public void fundsChanged() {
    // money is no result
  }

  @Override
  public void optionsChanged() {
    // the run notes what counts of them
  }

  private void lookAtYears() {
    if (watched == null) {
      return;
    }
    RunState before = seen;
    RunState run = watched.run().get().orElse(null);
    seen = run;
    if (before == null
        || run == null
        || before.id() != run.id()
        || before.years().size() >= run.years().size()) {
      return;
    }
    Optional<String> week =
        WeeklyRuns.weekOf(run, clock.instant().atOffset(ZoneOffset.UTC).toLocalDate());
    Set<ScoreCategory> marks =
        week.isPresent() ? WEEKLY_MARKS : isOnAnOrdinaryMap(run) ? YEAR_MARKS : ImmutableSet.of();
    marks.forEach(category -> {
      int years = category.getYears();
      if (before.years().size() < years && run.years().size() >= years) {
        List<RunYear> played = run.years().subList(0, years);
        int points = Ints.saturatedCast(played.getLast().points());
        enter(run, category, week.orElse(""), points, played);
      }
    });
  }

  private static boolean isOnAnOrdinaryMap(RunState run) {
    return run.start() == RunStart.NEW_MAP || run.start() == RunStart.CHALLENGE;
  }

  private void enter(
      RunState run, ScoreCategory category, String subject, int value, List<RunYear> years) {
    ScoreBoard board = new ScoreBoard(category, subject, run.mode(), run.level(), run.hasAids());
    ScoreEntry entry =
        new ScoreEntry(
            run.id(),
            board,
            value,
            LocalDate.now(clock),
            watched == null ? "" : watched.cityName().get(),
            years.stream().map(year -> Ints.saturatedCast(year.points())).toList(),
            new RunOrigin(run.start(), run.seed()),
            watched == null ? null : watched.facts().apply(run));
    List<ScoreEntry> before = scores.entries(board);
    scores.add(entry);
    int place = scores.entries(board).indexOf(entry);
    if (place < 0 || before.contains(entry)) {
      return;
    }
    scores.save();
    OptionalInt best =
        before.isEmpty() ? OptionalInt.empty() : OptionalInt.of(before.getFirst().value());
    boolean ownBest = !before.isEmpty() && before.getFirst().runId() == run.id();
    listener.accept(new EnteredResult(entry, place + 1, best, ownBest));
  }
}
