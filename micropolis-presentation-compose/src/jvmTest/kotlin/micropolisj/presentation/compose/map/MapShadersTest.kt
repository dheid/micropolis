package micropolisj.presentation.compose.map

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.jetbrains.skia.RuntimeEffect
import org.junit.jupiter.api.Test

/**
 * Every shader text of the map must compile, so that a typo breaks the build, not the running game.
 */
class MapShadersTest {
  @Test
  fun listsEveryMapShaderByName() {
    assertThat(MAP_SHADERS.keys)
      .containsExactlyInAnyOrder(
        "tileMap",
        "sharpBilinear",
        "nearestPixel",
        "identity",
        "spriteShadow",
        "tiltShift",
        "smog",
        "glowBright",
        "shockWave",
        "fireworkBurst",
        "groundVariation",
        "fireGlow",
        "nightLight",
        "waterMirror",
        "buildingShadow",
        "toolPreview",
        "radiation",
        "contactShade",
        "shapedLight",
        "waterDepth",
        "cloudShadow",
        "miniMap",
        "heatHaze",
        "panelGlint",
        "stageLight",
        "colorGrade",
        "highCloud",
        "spriteUpscale",
        "flowLines",
      )
  }

  @Test
  fun compilesEveryMapShader() {
    assertThatCode {
      MAP_SHADERS.values.forEach { RuntimeEffect.makeForShader(it) }
    }
      .doesNotThrowAnyException()
  }
}
