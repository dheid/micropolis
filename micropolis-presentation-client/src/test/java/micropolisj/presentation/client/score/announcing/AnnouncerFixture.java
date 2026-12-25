package micropolisj.presentation.client.score.announcing;

import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.Notice;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.WatchedRun;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import org.jspecify.annotations.Nullable;

/** An announcer with everything around it, and the turns of the user interface. */
@Getter(AccessLevel.PACKAGE)
final class AnnouncerFixture {

  private final City city = new City(new Random(1));

  private final NotificationBoard board =
      new NotificationBoard(city.getMapSource(), rule -> false, () -> GameMode.MODERN);

  private final MessageLog messages = new MessageLog();

  private final List<HighscoreModel> opened = new ArrayList<>();

  private final Queue<Runnable> turns = new ArrayDeque<>();

  private final KeptScores scores;

  private final ResultAnnouncer announcer;

  private @Nullable Scenario scenario;

  private long points;

  AnnouncerFixture(Path folder) {
    scores =
        new KeptScores(
            folder,
            Clock.fixed(Instant.parse("2026-12-25T10:00:00Z"), ZoneOffset.UTC),
            Runnable::run);
    announcer =
        new ResultAnnouncer(board, messages, scores, this::watched, opened::add, turns::add);
  }

  private WatchedRun watched() {
    Optional<RunState> run =
        Optional.ofNullable(scenario)
            .map(played ->
                new RunState(7, RunStart.SCENARIO, 1, 0, 1, GameMode.MODERN, Set.of(), List.of()));
    return new WatchedRun(
        city.getCityEvents(),
        () -> run,
        () -> 0,
        () -> points,
        () -> Optional.ofNullable(scenario),
        () -> "Springfield",
        state -> new RunFacts(null, null, null, null, null, null, null, null, null, null, null),
        () -> GameMode.MODERN);
  }

  /** The open notice. */
  Notice notice() {
    return checkNotNull(board.getView()).notice();
  }

  /** Puts another run into the list. */
  void keep(EnteredResult result, long runId) {
    ScoreEntry entry = result.entry();
    scores
        .list()
        .add(
            new ScoreEntry(
                runId,
                entry.board(),
                entry.value(),
                entry.day(),
                entry.cityName(),
                entry.course()));
  }

  /** The result, after it entered the list as the keeper does before it tells of it. */
  EnteredResult kept(EnteredResult result) {
    scores.list().add(result.entry());
    return result;
  }

  void lose(Scenario played, long reached) {
    scenario = played;
    points = reached;
  }

  /** Runs what waits for the next turn of the user interface. */
  void turn() {
    while (!turns.isEmpty()) {
      turns.remove().run();
    }
  }
}
