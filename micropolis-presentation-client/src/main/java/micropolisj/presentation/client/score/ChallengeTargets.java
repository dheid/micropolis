package micropolisj.presentation.client.score;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The targets of the runs that accepted a challenge, the newest 200 of them. */
public final class ChallengeTargets {

  private static final int MOST = 200;

  private final Map<Long, ChallengeTarget> byRun = new LinkedHashMap<>();

  /** The target of the run, empty for a run that accepted no challenge. */
  public Optional<ChallengeTarget> targetOf(long runId) {
    return Optional.ofNullable(byRun.get(runId));
  }

  /** Takes up a target, instead of the one the run had. */
  public void keep(ChallengeTarget target) {
    byRun.put(target.runId(), target);
    if (byRun.size() > MOST) {
      byRun.remove(byRun.keySet().iterator().next());
    }
  }

  /** The targets, the one of the oldest run first. */
  List<ChallengeTarget> all() {
    return List.copyOf(byRun.values());
  }
}
