package micropolisj.presentation.compose.effect

import micropolisj.presentation.compose.map.GLOW_BRIGHT_EFFECT
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageFilter

/** The luminance from which a pixel glows. */
private const val GLOW_THRESHOLD = 0.72f

/** Half the width of the soft edge around the threshold. */
private const val GLOW_KNEE = 0.08f

/** How wide the glow spreads, in screen pixels. */
private const val GLOW_SIGMA = 6f

/** The color of the glow: warm, as that of a bright light in a camera. */
private const val GLOW_RED = 1f
private const val GLOW_GREEN = 0.92f
private const val GLOW_BLUE = 0.75f

/**
 * The bloom of the bright pixels, such as lit windows and fire: they are kept, blurred widely and
 * laid over the map, which makes no pixel darker and none brighter than white.
 */
internal fun glowEffect(): MapPostEffect =
  MapPostEffect(
    GLOW_BRIGHT_EFFECT,
    uniforms = { builder, _ ->
      builder.uniform("threshold", GLOW_THRESHOLD)
      builder.uniform("knee", GLOW_KNEE)
      builder.uniform("warmth", GLOW_RED, GLOW_GREEN, GLOW_BLUE)
    },
    finish = { bright, input ->
      val blurred = ImageFilter.makeBlur(GLOW_SIGMA, GLOW_SIGMA, FilterTileMode.DECAL, bright, null)
      ImageFilter.makeBlend(BlendMode.SCREEN, input, blurred, null)
    },
  )
