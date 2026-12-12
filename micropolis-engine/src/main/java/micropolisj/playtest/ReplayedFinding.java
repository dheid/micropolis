package micropolisj.playtest;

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
