package micropolisj.presentation.compose.effect

import java.util.OptionalLong
import micropolisj.presentation.client.particle.ParticleSink
import micropolisj.presentation.client.particle.ParticleSource

/** A source that has nothing to do, and counts the frames it was asked to move on. */
internal class RestingSource : ParticleSource {
  var advances = 0
    private set

  override fun advance(millis: Int) {
    advances++
  }

  override fun forEach(sink: ParticleSink) = Unit

  override fun isSettled(): Boolean = true
}

/** A source that is settled once it moved on [settlesAfterAdvances] times. */
internal class FadingSource(private val settlesAfterAdvances: Int) : ParticleSource {
  var advances = 0
    private set

  override fun advance(millis: Int) {
    advances++
  }

  override fun forEach(sink: ParticleSink) = Unit

  override fun isSettled(): Boolean = advances >= settlesAfterAdvances
}

/** A source that rests for [dueMillis], then starts something that needs frames. */
internal class DueSource(private var dueMillis: Long) : ParticleSource {
  var isFired = false
    private set

  override fun advance(millis: Int) {
    dueMillis -= millis
    if (dueMillis <= 0) isFired = true
  }

  override fun forEach(sink: ParticleSink) = Unit

  override fun isSettled(): Boolean = !isFired

  override fun nextChangeInMillis(): OptionalLong =
    if (isFired) OptionalLong.empty() else OptionalLong.of(dueMillis)
}
