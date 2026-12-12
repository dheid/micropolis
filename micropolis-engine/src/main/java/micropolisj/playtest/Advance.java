package micropolisj.playtest;

/**
 * The outcome of a step command: the steps taken and why it ended, {@code done} if all requested
 * steps were taken.
 */
record Advance(int steps, String stop) {}
