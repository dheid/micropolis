package micropolisj.playtest;

/**
 * The outcome of a step command: the steps taken and why it ended, {@code DONE} if all requested
 * steps were taken.
 */
record Advance(int steps, String stop) {}
