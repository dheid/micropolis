package micropolisj.presentation.client.score.announcing;

import java.time.LocalDate;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.EnteredResult;

/** Results as the keeper tells them. */
final class Results {

  private Results() {}

  static ScoreBoard board(ScoreCategory category) {
    return new ScoreBoard(category, "", GameMode.MODERN, 1, /* aided= */ false);
  }

  static EnteredResult first(ScoreCategory category, int value) {
    return entered(board(category), value, OptionalInt.empty());
  }

  static EnteredResult after(ScoreCategory category, int value, int bestBefore) {
    return entered(board(category), value, OptionalInt.of(bestBefore));
  }

  static EnteredResult ofOwnRun(ScoreCategory category, int value, int bestBefore) {
    return new EnteredResult(
        entry(board(category), value), 1, OptionalInt.of(bestBefore), /* ownBest= */ true);
  }

  static EnteredResult entered(ScoreBoard board, int value, OptionalInt bestBefore) {
    return new EnteredResult(entry(board, value), 1, bestBefore, /* ownBest= */ false);
  }

  private static ScoreEntry entry(ScoreBoard board, int value) {
    return new ScoreEntry(7, board, value, LocalDate.of(2026, 12, 25), "Springfield", List.of());
  }

  /** The run of a scenario that is being played. */
  static RunState scenarioRun(Scenario played) {
    return new RunState(7, RunStart.SCENARIO, 1, 0, 1, GameMode.MODERN, Set.of(), List.of());
  }

  static RunFacts noFacts() {
    return new RunFacts(null, null, null, null, null, null, null, null, null, null, null);
  }
}
