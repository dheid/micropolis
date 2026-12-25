package micropolisj.gameplay.move;

/**
 * A checkpoint of the city was captured just before a disaster changed it, so it happened in the
 * middle of a frame, or of a {@link DisasterMove}, and is noted after that move. Like a {@link
 * CaptureMove} it draws a new seed.
 */
public record DisasterCaptureMove() implements PlayerMove {}
