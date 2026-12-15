package micropolisj.presentation.playtest.check;

/** How bad a finding is, from which CI derives the priority of an issue. */
public enum Severity {
  CRASH,
  BROKEN_INVARIANT,
  ANOMALY
}
