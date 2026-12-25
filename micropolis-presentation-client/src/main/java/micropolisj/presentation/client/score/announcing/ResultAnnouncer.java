package micropolisj.presentation.client.score.announcing;

import com.google.common.primitives.Ints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.keeping.WatchedRun;
import micropolisj.presentation.client.score.listing.HighscoreModel;
import micropolisj.presentation.client.score.listing.RunningCity;
import micropolisj.presentation.client.score.standing.Standing;
import micropolisj.presentation.client.score.standing.Standings;

/**
 * Puts results into the messages and, if they are news, into a notice. The results of one moment,
 * such as a year and a population reached together, make one notice. Only the thread of the user
 * interface may use it.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ResultAnnouncer implements Consumer<EnteredResult> {

  private final NotificationBoard notices;

  private final MessageLog messages;

  private final KeptScores scores;

  /** The city being played at the time of asking. */
  private final Supplier<WatchedRun> city;

  /** Shows the highscores. */
  private final Consumer<HighscoreModel> window;

  /** Runs a task on the thread of the user interface, after what runs there now. */
  private final Executor ui;

  private final List<EnteredResult> pending = new ArrayList<>();

  // announced a turn later, so that the notice of the city about the same mark is open by then
  @Override
  public void accept(EnteredResult result) {
    boolean firstOfItsMoment = pending.isEmpty();
    pending.add(result);
    if (firstOfItsMoment) {
      ui.execute(this::announce);
    }
  }

  /**
   * Says what a lost scenario reached, in the messages and for the dialog that asks what to play.
   * The words follow the language; they are empty for a city that enters no list.
   */
  public Supplier<String> announceLoss() {
    WatchedRun played = city.get();
    Optional<RunState> run = played.run().get().filter(state -> state.start() == RunStart.SCENARIO);
    Optional<Scenario> scenario = played.scenario().get();
    if (run.isEmpty() || scenario.isEmpty()) {
      return () -> "";
    }
    RunState state = run.orElseThrow();
    ScoreBoard board =
        new ScoreBoard(
            ScoreCategory.SCENARIO,
            scenario.orElseThrow().getKey(),
            state.mode(),
            state.level(),
            state.hasAids());
    int points = Ints.saturatedCast(played.points().getAsLong());
    OptionalInt best =
        scores.list().entries(board).stream().mapToInt(ScoreEntry::value).findFirst();
    Supplier<String> words = () -> ResultWording.lost(board, points, best);
    messages.explain(null, words, null);
    return words;
  }

  private void announce() {
    List<EnteredResult> results = new ArrayList<>(pending);
    pending.clear();
    // the years before the races, however the city told them
    results.sort(Comparator.comparing(result -> result.entry().board().category()));
    results.forEach(this::write);
    ChallengeJudge judge = new ChallengeJudge(scores);
    Map<EnteredResult, ChallengeTarget> reached = new LinkedHashMap<>();
    results.forEach(
        result -> judge.reached(result).ifPresent(target -> reached.put(result, target)));
    reached.forEach((result, target) ->
        messages.explain(null, () -> ResultWording.challengeLine(result, target), null));
    List<EnteredResult> news =
        results.stream()
            .filter(result -> reached.containsKey(result) || ResultWording.isNews(result))
            .toList();
    if (!news.isEmpty()) {
      ScoreBoard board = news.getFirst().entry().board();
      notices.announceResult(() -> ResultWording.notice(news, reached), () -> show(board));
    }
  }

  private void write(EnteredResult result) {
    ScoreBoard board = result.entry().board();
    // as it stands now, so that a later result does not change the line
    Standing standing =
        Standings.among(
            scores.list().entries(board).stream().map(ScoreEntry::value).toList(),
            result.entry().value(),
            board.category());
    messages.explain(null, () -> ResultWording.line(result, standing), null);
  }

  private void show(ScoreBoard board) {
    WatchedRun played = city.get();
    HighscoreModel model =
        new HighscoreModel(
            new RunningCity(played.run().get(), played.scenario().get()), Optional.of(board));
    scores.whenRead(model::show, ui);
    window.accept(model);
  }
}
