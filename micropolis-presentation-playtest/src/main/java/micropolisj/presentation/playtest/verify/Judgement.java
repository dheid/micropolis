package micropolisj.presentation.playtest.verify;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.weekly.WeeklyMap;
import micropolisj.presentation.client.score.weekly.WeeklyRuns;
import org.jspecify.annotations.Nullable;

/** Compares what a player says about a run with what its replay reached. */
final class Judgement {

  private Judgement() {}

  /**
   * The verdict of a replayed run.
   *
   * @param submission what the player says, for a board of unaided results
   * @param record the moves that were replayed
   * @param run the run at the end of the replay
   * @param watched the boards the replay reached
   * @param today the current date in UTC
   */
  static Verdict judge(
      Submission submission, RunRecord record, RunState run, RunWatcher watched, LocalDate today) {
    ScoreBoard board = submission.board();
    if (!fits(board, record, run, today)) {
      return Verdict.refused(RefusalReason.WRONG_START);
    }
    Optional<ScoreEntry> reached = watched.entry(board);
    if (reached.isPresent()) {
      ScoreEntry entry = reached.get();
      return entry.value() == submission.value()
          ? Verdict.accepted(entry.value(), withoutVersion(entry.facts()))
          : Verdict.refused(RefusalReason.VALUE_DIFFERS);
    }
    ScoreBoard aided =
        new ScoreBoard(
            board.category(), board.subject(), board.mode(), board.level(), /* aided= */ true);
    return Verdict.refused(
        watched.entry(aided).isPresent() ? RefusalReason.AIDED : RefusalReason.VALUE_DIFFERS);
  }

  private static boolean fits(ScoreBoard board, RunRecord record, RunState run, LocalDate today) {
    return run.level() == board.level()
        && run.mode() == board.mode()
        && startFits(board, record, run, today);
  }

  private static boolean startFits(
      ScoreBoard board, RunRecord record, RunState run, LocalDate today) {
    Scenario scenario = record.scenario();
    return switch (board.category()) {
      case SCENARIO -> scenario != null && scenario.getKey().equals(board.subject());
      case WEEKLY -> isMapOfTheWeek(board.subject(), record, run, today);
      case AFTER_10_YEARS,
          AFTER_25_YEARS,
          AFTER_50_YEARS,
          RACE_TO_10_000,
          RACE_TO_50_000,
          RACE_TO_100_000 ->
          (record.start() == RunStart.NEW_MAP || record.start() == RunStart.CHALLENGE)
              && hasStartingRules(record);
    };
  }

  /**
   * The game founds a city only with the starting rules of its mode, so other ones were written
   * into the record, where they would count as no aid.
   */
  private static boolean hasStartingRules(RunRecord record) {
    return record.rules().equals(record.mode().startingRules());
  }

  /**
   * Stricter than the game, which takes any of the seeds that a week can have: only the one that is
   * the map of the week counts, founded with the starting rules.
   */
  private static boolean isMapOfTheWeek(
      String week, RunRecord record, RunState run, LocalDate today) {
    // only a week that is not in the future and whose seeds, level and mode fit
    if (!WeeklyRuns.weekOf(run, today).equals(Optional.of(week))) {
      return false;
    }
    LocalDate monday = LocalDate.parse(week + "-1", DateTimeFormatter.ISO_WEEK_DATE);
    return WeeklyMap.onDay(monday).seed() == record.seed() && hasStartingRules(record);
  }

  /** The version is the one of the checker, which says nothing about the game of the player. */
  private static @Nullable RunFacts withoutVersion(@Nullable RunFacts facts) {
    return facts == null
        ? null
        : new RunFacts(
            facts.population(),
            facts.rating(),
            facts.approval(),
            facts.funds(),
            facts.debt(),
            facts.taxRate(),
            facts.disasters(),
            facts.disastersOn(),
            facts.worstProblem(),
            facts.aids(),
            /* gameVersion= */ null);
  }
}
