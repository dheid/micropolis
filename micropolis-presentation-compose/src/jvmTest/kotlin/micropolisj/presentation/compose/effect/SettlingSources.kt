package micropolisj.presentation.compose.effect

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
