package micropolisj.presentation.client.score;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.Getter;

/** The results of the player, the best of each board first. */
public final class LocalScores {

  private static final int MAX_PER_BOARD = 100;

  private final Map<ScoreBoard, List<ScoreEntry>> byBoard = new LinkedHashMap<>();

  /** What the runs of accepted challenges are played to reach. */
  @Getter private final ChallengeTargets challenges = new ChallengeTargets();

  /** How far the runs had come when their cities were last written. */
  @Getter private final SeenRuns seenRuns = new SeenRuns();

  /** What the player published, kept even when its result leaves the list. */
  @Getter private final Submissions submissions = new Submissions();

  /**
   * Takes up a result. A run is on a board once, with its better value, and a board keeps its best
   * hundred.
   */
  public void add(ScoreEntry entry) {
    ScoreCategory category = entry.board().category();
    List<ScoreEntry> entries = byBoard.computeIfAbsent(entry.board(), board -> new ArrayList<>());
    Optional<ScoreEntry> earlier =
        entries.stream().filter(other -> other.runId() == entry.runId()).findFirst();
    if (earlier.isPresent()) {
      if (category.compare(entry.value(), earlier.get().value()) >= 0) {
        return;
      }
      entries.remove(earlier.get());
    }
    entries.add(entry);
    entries.sort(bestFirst(category));
    if (entries.size() > MAX_PER_BOARD) {
      entries.remove(MAX_PER_BOARD);
    }
  }

  /** The same results in a list of their own, which later changes of this one leave alone. */
  public LocalScores copy() {
    LocalScores copy = new LocalScores();
    byBoard.values().forEach(entries -> entries.forEach(copy::add));
    challenges.all().forEach(copy.challenges::keep);
    seenRuns.all().forEach(run -> copy.seenRuns.keep(run.runId(), run.years()));
    submissions.all().forEach(copy.submissions::keep);
    return copy;
  }

  /** The results of the board, the best first. */
  public List<ScoreEntry> entries(ScoreBoard board) {
    return List.copyOf(byBoard.getOrDefault(board, List.of()));
  }

  /** The boards that have results, in the order of their first one. */
  public List<ScoreBoard> boards() {
    return List.copyOf(byBoard.keySet());
  }

  /** Forgets the result. */
  public void remove(ScoreEntry entry) {
    byBoard.computeIfPresent(
        entry.board(),
        (board, entries) -> {
          entries.remove(entry);
          return entries.isEmpty() ? null : entries;
        });
  }

  /** Among equal values the one reached first is ahead, then the run with the lower number. */
  private static Comparator<ScoreEntry> bestFirst(ScoreCategory category) {
    Comparator<ScoreEntry> byValue =
        (first, second) -> category.compare(first.value(), second.value());
    return byValue.thenComparing(ScoreEntry::day).thenComparingLong(ScoreEntry::runId);
  }
}
