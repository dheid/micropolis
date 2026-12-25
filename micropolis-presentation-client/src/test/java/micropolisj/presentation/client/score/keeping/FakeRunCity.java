package micropolisj.presentation.client.score.keeping;

import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.jspecify.annotations.Nullable;

/** A city of which a test sets the run, and the keeper that watches it. */
final class FakeRunCity implements CityEventSource {

  static final LocalDate DAY = LocalDate.of(2026, 12, 25);

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-25T10:00:00Z"), ZoneOffset.UTC);

  @Getter(AccessLevel.PACKAGE)
  private final List<EnteredResult> entered = new ArrayList<>();

  private final KeptScores scores;
  private final ScoreKeeper keeper;
  private final List<CityListener> listeners = new ArrayList<>();
  private @Nullable RunState run;

  @Setter(AccessLevel.PACKAGE)
  private int week;

  @Setter(AccessLevel.PACKAGE)
  private long points;

  private @Nullable Scenario scenario;

  FakeRunCity(Path folder) {
    scores = new KeptScores(folder, CLOCK, Runnable::run);
    keeper = new ScoreKeeper(scores, CLOCK, entered::add);
  }

  /** Lets the keeper watch the city with the run it has now. */
  FakeRunCity followed() {
    keeper.follow(
        new WatchedRun(
            this,
            () -> Optional.ofNullable(run),
            () -> week,
            () -> points,
            () -> Optional.ofNullable(scenario),
            () -> "Springfield",
            state ->
                new RunFacts(
                    null, null, null, null, null, null, null, null, null, state.aids(), null)));
    return this;
  }

  /** A city with a run of the given start that has closed this many years. */
  FakeRunCity playing(RunStart start, int years) {
    run = FakeRuns.state(start, years, Set.of());
    return this;
  }

  FakeRunCity playingScenario(Scenario played) {
    scenario = played;
    return playing(RunStart.SCENARIO, 0);
  }

  /** The run now has this many years, and the city tells that it was evaluated. */
  void closeYears(int years) {
    RunState now = checkNotNull(run);
    run = FakeRuns.state(now.start(), years, now.aids());
    listeners.forEach(CityListener::evaluationChanged);
  }

  void useAnAid() {
    RunState now = checkNotNull(run);
    run = FakeRuns.state(now.start(), now.years().size(), Set.of(RunAid.WENT_BACK));
  }

  void tell(MicropolisMessage message) {
    listeners.forEach(listener -> listener.cityMessage(message, null));
  }

  List<ScoreEntry> entries(ScoreCategory category, String subject, boolean aided) {
    return scores.list().entries(new ScoreBoard(category, subject, GameMode.MODERN, 1, aided));
  }

  @Override
  public void subscribe(CityListener listener) {
    listeners.add(listener);
  }

  @Override
  public void unsubscribe(CityListener listener) {
    listeners.remove(listener);
  }
}
