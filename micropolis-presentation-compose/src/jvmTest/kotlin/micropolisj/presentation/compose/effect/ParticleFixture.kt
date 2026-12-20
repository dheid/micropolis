package micropolisj.presentation.compose.effect

import java.util.Random
import micropolisj.presentation.client.particle.ParticleField
import micropolisj.presentation.client.particle.ParticleRule

internal const val DOT_COLOR: Int = 0xFFFF00FF.toInt()

/** A field whose dots fall slowly, with one hundred of them already alive. */
internal fun fallingField(): ParticleField =
  ParticleField(ParticleRule(1000, 0f, 0.1f, 0f, 60_000, DOT_COLOR, 16f), Random(1), 100).also {
    it.advance(100)
  }

/** Where the dots of this field are. */
internal fun ParticleField.positions(): List<Pair<Float, Float>> {
  val dots = mutableListOf<Pair<Float, Float>>()
  forEach { x, y, _, _ -> dots.add(x to y) }
  return dots
}
