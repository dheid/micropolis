package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.YearStartOverlays
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE

/** The map of how the land value changed since the year turned. */
class MiniMapChangeTest {
  private val year = ChangingYear()
  private val yearStart = YearStartOverlays()

  @Test
  fun drawsTheRiseAndTheHatchedFall() {
    year.follow(yearStart)
    year.turn()
    year.change()

    val drawn = render(MapState.LANDVALUE_CHANGE_OVERLAY)

    assertThat(GoldenImage.blended("minimap-landvalue_change_overlay").mismatch(drawn)).isEmpty()
  }

  @Test
  fun drawsTheChangeOfCrimeWithTheRiseHatched() {
    year.follow(yearStart)
    year.turn()
    year.change()

    val drawn = render(MapState.CRIME_CHANGE_OVERLAY)

    assertThat(GoldenImage.blended("minimap-crime_change_overlay").mismatch(drawn)).isEmpty()
  }

  @Test
  fun drawsTheChangeOfPollutionWithTheRiseHatched() {
    year.follow(yearStart)
    year.turn()
    year.change()

    val drawn = render(MapState.POLLUTION_CHANGE_OVERLAY)

    assertThat(GoldenImage.blended("minimap-pollution_change_overlay").mismatch(drawn)).isEmpty()
  }

  @Test
  fun drawsThePlainMapWhileTheChangeIsUnknown() {
    year.follow(yearStart)
    year.change()

    assertThat(pixels(render(MapState.LANDVALUE_CHANGE_OVERLAY)))
      .isEqualTo(pixels(render(MapState.ALL)))
  }

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH)

  private fun render(state: MapState): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(
          year.city,
          state,
          frame = null,
          modifier = Modifier.fillMaxSize(),
          yearStart = yearStart,
        )
      }
    val png =
      try {
        checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
      } finally {
        scene.close()
      }
    return ImageIO.read(ByteArrayInputStream(png.bytes))
  }
}
