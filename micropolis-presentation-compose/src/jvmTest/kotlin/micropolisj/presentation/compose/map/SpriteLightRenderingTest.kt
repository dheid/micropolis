package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIZE = 10 * TILE
private const val WIDTH = 48
private const val HALF = 500

private fun drawn(
  kind: SpriteKind,
  light: LightMix? = null,
  tint: TileTint = TileTints.none(),
): BufferedImage {
  ImageComposeScene(1, 1) {}.close()
  return picture(SIZE, SIZE) {
    drawSprites(
      arrayOf(HoveringSprite(kind, 1, WIDTH)),
      SpriteImages(),
      TILE,
      MapScaling.PIXELATED,
      light = light,
      tint = tint,
    )
  }
}

private fun brightness(image: BufferedImage): Long =
  (0 until image.height).sumOf { y ->
    (0 until image.width).sumOf { x ->
      val argb = image.getRGB(x, y)
      if (argb ushr 24 == 0) 0L
      else ((argb shr 16 and 0xFF) + (argb shr 8 and 0xFF) + (argb and 0xFF)).toLong()
    }
  }

private fun pixelsOf(image: BufferedImage): List<Int> =
  (0 until image.height).flatMap { y -> (0 until image.width).map { x -> image.getRGB(x, y) } }

private fun inPhase(phase: DayPhase) = LightMix(phase, phase, 0)

/** The sprites are as dark as the map around them. */
class SpriteLightRenderingTest {
  @Test
  fun darkensAnAirplaneAtFullNight() {
    val night = brightness(drawn(SpriteKind.AIR, inPhase(DayPhase.NIGHT)))
    val noon = brightness(drawn(SpriteKind.AIR, inPhase(DayPhase.DAY)))

    assertThat(night).isLessThan(noon)
  }

  @Test
  fun darkensACarOfTheTrafficAtFullNight() {
    val night = brightness(drawn(SpriteKind.BUS, inPhase(DayPhase.NIGHT)))
    val noon = brightness(drawn(SpriteKind.BUS, inPhase(DayPhase.DAY)))

    assertThat(night).isLessThan(noon)
  }

  @Test
  fun drawsMidwayBetweenNoonAndNightInTheDusk() {
    val dusk = LightMix(DayPhase.DAY, DayPhase.NIGHT, HALF)
    val midway = brightness(drawn(SpriteKind.AIR, dusk))
    val noon = brightness(drawn(SpriteKind.AIR, inPhase(DayPhase.DAY)))

    assertThat(midway).isLessThan(noon)
  }

  @Test
  fun darkensTheSpritesWithTheNightLookToo() {
    val night = brightness(drawn(SpriteKind.AIR, tint = NightTint.night()))
    val noon = brightness(drawn(SpriteKind.AIR))

    assertThat(night).isLessThan(noon)
  }

  @Test
  fun keepsAnExplosionBrightAtNight() {
    val night = drawn(SpriteKind.EXP, inPhase(DayPhase.NIGHT))
    val noon = drawn(SpriteKind.EXP)

    assertThat(pixelsOf(night)).isEqualTo(pixelsOf(noon))
  }

  @Test
  fun drawsEverySpriteAsBeforeWithoutALight() {
    val none = drawn(SpriteKind.AIR)
    val noon = drawn(SpriteKind.AIR, inPhase(DayPhase.DAY))

    assertThat(pixelsOf(none)).isEqualTo(pixelsOf(noon))
  }
}
