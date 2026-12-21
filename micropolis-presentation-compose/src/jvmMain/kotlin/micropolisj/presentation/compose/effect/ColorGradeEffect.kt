package micropolisj.presentation.compose.effect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import micropolisj.presentation.client.maplook.effect.CityMood
import micropolisj.presentation.compose.map.COLOR_GRADE_EFFECT

/** The share by which the corners are darker than the middle at most. */
internal const val VIGNETTE = 0.12f

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * The colors of the map for the mood of the city: the [mood] shown now, which eases toward the
 * [target]. A change of the mood draws the layer of the effect again without composing it again.
 */
internal class ColorGradeEffect {
  var mood: CityMood by mutableStateOf(CityMood.NEUTRAL)
  var target: CityMood by mutableStateOf(CityMood.NEUTRAL)

  val effect: MapPostEffect =
    MapPostEffect(
      COLOR_GRADE_EFFECT,
      uniforms = { builder, size ->
        val shown = mood
        builder.uniform("size", size.width, size.height)
        builder.uniform("saturation", shown.saturation())
        builder.uniform("warmth", shown.warmth())
        builder.uniform("vignette", VIGNETTE)
      },
    )
}

/**
 * Moves the mood of [grade] toward [target], one step for each frame that [nextFrame] gives (its
 * time in nanoseconds), and asks for no frame once the target is shown. Cancelling it stops the
 * frames.
 */
internal suspend fun easeMood(
  grade: ColorGradeEffect,
  target: CityMood,
  nextFrame: suspend () -> Long,
) {
  if (grade.mood == target) return
  var previous = nextFrame()
  while (grade.mood != target) {
    val now = nextFrame()
    grade.mood = grade.mood.approach(target, (now - previous) / NANOS_PER_MILLI)
    previous = now
  }
}
