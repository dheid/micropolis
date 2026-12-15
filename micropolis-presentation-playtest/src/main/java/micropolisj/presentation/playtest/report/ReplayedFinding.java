package micropolisj.presentation.playtest.report;

import micropolisj.presentation.playtest.check.Check;
import micropolisj.presentation.playtest.check.Finding;
import micropolisj.presentation.playtest.check.Severity;

/** The verdict of a replay about one recorded finding. */
record ReplayedFinding(
    String id, Check check, Severity severity, String fingerprint, Verdict verdict) {

  static ReplayedFinding judge(Finding recorded, boolean seenAgain) {
    return new ReplayedFinding(
        recorded.id(),
        recorded.check(),
        recorded.severity(),
        recorded.fingerprint(),
        seenAgain ? Verdict.CONFIRMED : Verdict.NOT_REPRODUCED);
  }

  boolean isDefect() {
    return verdict == Verdict.CONFIRMED && severity != Severity.ANOMALY;
  }
}
