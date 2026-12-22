package micropolisj.presentation.playtest.sweep;

/**
 * What one run leaves behind, so that its city can be let go: the line to print and the exit code a
 * single session would have ended with.
 */
public record SeedResult(SweepLine line, int exitCode) {}
