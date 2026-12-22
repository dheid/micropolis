package micropolisj.presentation.compose.film

private const val MILLIS_PER_SECOND = 1000L
private const val NANOS_PER_SECOND = 1_000_000_000L

/**
 * When the frames of a film start that shows [framesPerSecond] of them: the first one with the
 * film, each next one a frame later. A frame belongs to the time it starts in.
 */
internal class FrameTimes(private val framesPerSecond: Int) {

  /** How many frames start before [millis] of the film have passed. */
  fun countBefore(millis: Long): Int =
    ((millis * framesPerSecond + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt()

  /** The millisecond of the film that [frame] starts in. */
  fun millisOf(frame: Int): Long = frame * MILLIS_PER_SECOND / framesPerSecond

  /** The start of [frame] in nanoseconds of the film, as the frame clock of the scene counts. */
  fun nanosOf(frame: Int): Long = frame * NANOS_PER_SECOND / framesPerSecond
}
