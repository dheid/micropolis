package micropolisj.gameplay.move;

/**
 * A checkpoint of the city was captured. A capture draws a new seed, so it changes everything that
 * chance decides afterwards.
 */
public record CaptureMove() implements PlayerMove {}
