package micropolisj.presentation.compose.effect

import micropolisj.presentation.compose.map.TILT_SHIFT_EFFECT

/** The share of the height that is blurred at the top and at the bottom. */
internal const val TILT_BAND = 0.12f

/** The largest sample distance of the blur in screen pixels. */
internal const val TILT_RADIUS = 5f

/** How much stronger the colors are; 1 keeps them. */
private const val TILT_VIVID = 1.15f

/** The miniature look of a tilt-shift lens. */
internal fun tiltShiftEffect(): MapPostEffect =
  MapPostEffect(
    TILT_SHIFT_EFFECT,
    uniforms = { builder, size ->
      builder.uniform("size", size.width, size.height)
      builder.uniform("band", TILT_BAND)
      builder.uniform("radius", TILT_RADIUS)
      builder.uniform("vivid", TILT_VIVID)
    },
  )
