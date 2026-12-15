package micropolisj.presentation.playtest.answer;

/**
 * The outcome of a step command: the steps taken and why it ended, {@code DONE} if all requested
 * steps were taken.
 */
public record Advance(int steps, String stop) {}
