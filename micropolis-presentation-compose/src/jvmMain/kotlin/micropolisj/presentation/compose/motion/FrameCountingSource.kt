package micropolisj.presentation.compose.motion

import java.util.OptionalLong
import micropolisj.presentation.client.particle.ParticleSink
import micropolisj.presentation.client.particle.ParticleSource

/**
 * A particle source that tells [counted] after each step of [source], so that a canvas that reads
 * something [counted] changes is drawn anew with every frame of the source, and with none while the
 * source rests.
 */
internal class FrameCountingSource(
  private val source: ParticleSource,
  private val counted: () -> Unit,
) : ParticleSource {
  override fun advance(millis: Int) {
    source.advance(millis)
    counted()
  }

  override fun forEach(sink: ParticleSink) = source.forEach(sink)

  override fun isSettled(): Boolean = source.isSettled

  override fun nextChangeInMillis(): OptionalLong = source.nextChangeInMillis()
}
