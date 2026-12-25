package micropolisj.presentation.client.score.announcing;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.ChallengeTargets;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.EnteredResult;
import micropolisj.presentation.client.score.keeping.KeptScores;

/** Notices the result that reaches the target of a challenge, once for each run. */
@RequiredArgsConstructor
final class ChallengeJudge {

  private final KeptScores scores;

  /** The target that the result reaches as the first one of its run; it then counts as told. */
  Optional<ChallengeTarget> reached(EnteredResult result) {
    ScoreEntry entry = result.entry();
    ChallengeTargets targets = scores.list().getChallenges();
    Optional<ChallengeTarget> reached =
        targets
            .targetOf(entry.runId())
            .filter(target -> !target.told() && !entry.board().aided())
            .filter(target -> target.category() == entry.board().category())
            .filter(target -> target.isMetBy(entry.value()));
    reached.ifPresent(target -> {
      targets.keep(target.asTold());
      scores.save();
    });
    return reached;
  }
}
