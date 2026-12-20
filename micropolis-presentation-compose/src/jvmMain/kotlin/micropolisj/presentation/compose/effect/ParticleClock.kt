package micropolisj.presentation.compose.effect

/** At most thirty updates a second, so that the particles cost little. */
private const val MIN_STEP_MILLIS = 33

/** A longer stall counts as this much, so that the particles do not jump after it. */
private const val MAX_STEP_MILLIS = 100

private const val NANOS_PER_MILLI = 1_000_000L

/** Says at each frame how much time the particles have to make up. */
internal class ParticleClock(private val minStepMillis: Int = MIN_STEP_MILLIS) {
  private var updatedAt: Long? = null

  /** The time since the last update, or 0 if the particles do not move at [frameNanos]. */
  fun millisDue(frameNanos: Long): Int {
    val last = updatedAt
    if (last == null) {
      updatedAt = frameNanos
      return 0
    }
    val elapsed = (frameNanos - last) / NANOS_PER_MILLI
    if (elapsed < minStepMillis) return 0
    updatedAt = frameNanos
    return elapsed.coerceAtMost(MAX_STEP_MILLIS.toLong()).toInt()
  }
}
