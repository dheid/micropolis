package micropolisj.presentation.playtest.verify;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Consumer;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.ScoreKeeper;
import micropolisj.presentation.client.score.keeping.WatchedRun;

/**
 * Watches a replayed city with the keeper of the game, so that the checker and the game cannot
 * disagree about when a result counts and what the city was like then.
 */
final class RunWatcher implements Consumer<City> {

  private final MemoryScores scores = new MemoryScores();

  private final ScoreKeeper keeper;

  RunWatcher(Clock clock) {
    keeper = new ScoreKeeper(scores, clock, result -> {});
  }

  @Override
  public void accept(City city) {
    keeper.follow(
        WatchedRun.ofParts(
            city.getCityEvents(),
            city.getRun(),
            city.getEvaluation(),
            city.getSimulation().time(),
            () -> "",
            city.getHistory().getChronicle(),
            city.getBudget(),
            city.getSettings()));
  }

  /** The result of the replayed run on the board, empty if it never reached it. */
  Optional<ScoreEntry> entry(ScoreBoard board) {
    return scores.entries(board).stream().findFirst();
  }
}
