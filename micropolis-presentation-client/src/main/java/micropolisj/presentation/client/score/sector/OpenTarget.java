package micropolisj.presentation.client.score.sector;

import com.google.common.primitives.Ints;
import java.util.Optional;
import micropolisj.gameplay.run.RunState;
import micropolisj.presentation.client.bestcity.RowText;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.LocalScores;

/** What the row says of a run that has a target of a friend still to reach. */
final class OpenTarget {

  private OpenTarget() {}

  /**
   * The row, empty once the target is reached, out of time or out of reach because of an aid, and
   * for a run without one.
   *
   * @param week the city time
   */
  static Optional<RowText> row(LocalScores known, RunState run, int week) {
    if (run.hasAids()) {
      return Optional.empty();
    }
    return known
        .getChallenges()
        .targetOf(run.id())
        .filter(target -> !target.told() && !hasReached(known, target))
        .flatMap(target -> ahead(target, run, week));
  }

  // the keeper enters the result before the player is told of it
  private static boolean hasReached(LocalScores known, ChallengeTarget target) {
    return known.boards().stream()
        .filter(board -> board.category() == target.category() && !board.aided())
        .flatMap(board -> known.entries(board).stream())
        .anyMatch(entry -> entry.runId() == target.runId() && target.isMetBy(entry.value()));
  }

  /** What is still ahead, empty once the time of the category is over. */
  private static Optional<RowText> ahead(ChallengeTarget target, RunState run, int week) {
    if (target.category().isRace()) {
      int left = target.target() - (week - run.startWeek());
      return left < 0 ? Optional.empty() : Optional.of(new TargetWeeks(left));
    }
    int years = run.years().size();
    if (years >= target.category().getYears()) {
      return Optional.empty();
    }
    long points = years == 0 ? 0 : run.years().getLast().points();
    return Optional.of(new TargetPoints(Ints.saturatedCast(target.target() - points)));
  }
}
