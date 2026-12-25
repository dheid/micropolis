package micropolisj.presentation.client.score.listing;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.text.GuiStrings;

/** Boards, results and cities for the tests of this package. */
final class Results {

  static final ScoreBoard TEN_YEARS =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ false);

  static final ScoreBoard CLASSIC_TEN_YEARS =
      new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.CLASSIC, 2, /* aided= */ true);

  static final ScoreBoard RACE =
      new ScoreBoard(ScoreCategory.RACE_TO_10_000, "", GameMode.MODERN, 1, /* aided= */ false);

  static final ScoreBoard TOKYO =
      new ScoreBoard(ScoreCategory.SCENARIO, "tokyo", GameMode.MODERN, 1, /* aided= */ false);

  private Results() {}

  static ScoreEntry entry(ScoreBoard board, long runId, int value, int day) {
    return new ScoreEntry(
        runId, board, value, LocalDate.of(2026, 12, day), "City " + runId, List.of());
  }

  static LocalScores scores(ScoreEntry... entries) {
    LocalScores scores = new LocalScores();
    for (ScoreEntry entry : entries) {
      scores.add(entry);
    }
    return scores;
  }

  /** A city founded on a new map, in the modern mode on medium. */
  static RunningCity founded(long runId) {
    return new RunningCity(Optional.of(run(runId, RunStart.NEW_MAP)), Optional.empty());
  }

  static RunningCity playingTokyo(long runId) {
    return new RunningCity(Optional.of(run(runId, RunStart.SCENARIO)), Optional.of(Scenario.TOKYO));
  }

  static RunningCity withoutRun() {
    return new RunningCity(Optional.empty(), Optional.empty());
  }

  static HighscoreModel shown(RunningCity city, ScoreEntry... entries) {
    HighscoreModel model = new HighscoreModel(city, Optional.empty());
    model.show(scores(entries));
    return model;
  }

  static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }

  private static RunState run(long runId, RunStart start) {
    return new RunState(runId, start, 7, 0, 1, GameMode.MODERN, Set.of(), List.of());
  }
}
