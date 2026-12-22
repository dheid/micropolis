package micropolisj.presentation.compose.effect

import micropolisj.presentation.client.maplook.effect.EffectBeat

/** A longer stall counts as this much, so that the particles do not jump after it. */
private const val MAX_STEP_MILLIS = 100

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * Says at each frame how much time the particles have to make up. They move once a beat
 * (`EffectBeat`), also while the speed of the frames is measured with one frame after the other.
 */
internal class ParticleClock {
  private var updatedAt: Long? = null

  /** The time since the last update, or 0 if the particles do not move at [frameNanos]. */
  fun millisDue(frameNanos: Long): Int {
    val last = updatedAt
    if (last == null) {
      updatedAt = frameNanos
      return 0
    }
    if (EffectBeat.beatOf(frameNanos) == EffectBeat.beatOf(last)) return 0
    updatedAt = frameNanos
    val elapsed = (frameNanos - last) / NANOS_PER_MILLI
    return elapsed.coerceAtMost(MAX_STEP_MILLIS.toLong()).toInt()
  }

  /** Forgets the last update, after a rest, so that the time of the rest is not made up. */
  fun reset() {
    updatedAt = null
  }
}
