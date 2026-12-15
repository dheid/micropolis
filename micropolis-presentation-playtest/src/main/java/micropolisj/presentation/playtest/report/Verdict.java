package micropolisj.presentation.playtest.report;

/** Whether a replay saw a finding again; only confirmed ones are defects. */
enum Verdict {
  CONFIRMED,
  NOT_REPRODUCED
}
