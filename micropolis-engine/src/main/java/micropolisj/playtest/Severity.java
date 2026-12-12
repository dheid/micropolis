package micropolisj.playtest;

/** How bad a finding is, from which CI derives the priority of an issue. */
enum Severity {
  CRASH,
  BROKEN_INVARIANT,
  ANOMALY
}
