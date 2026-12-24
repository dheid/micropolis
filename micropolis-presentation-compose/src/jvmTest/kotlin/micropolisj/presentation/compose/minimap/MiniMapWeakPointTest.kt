package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.picture.PlaytestPictures
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
private const val HEIGHT = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE
private const val WHITE = -0x1
private const val BLACK = -0x1000000

// the middle of the line of the powered map, the tile 7 of the wire row, is at this pixel
private const val MIDDLE_X = 23
private const val MIDDLE_Y = 17

// the middle of the bridge road of the traffic map, the tile (8, 6), at its center
private const val ROAD_X = 26
private const val ROAD_Y = 20

/** The cross on the weak points of the small power map. */
class MiniMapWeakPointTest {
  private fun render(vararg marks: CityLocation): BufferedImage {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT) {
        MiniMapPicture(
          poweredMap(),
          MapState.POWER_OVERLAY,
          frame = null,
          modifier = Modifier.fillMaxSize(),
          weakPoints = marks.toList(),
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

  private fun playtestPicture(
    city: MapSource,
    state: MapState,
    mode: GameMode,
    railsCountAsRoads: Boolean = false,
  ): BufferedImage =
    ImageIO.read(
      ByteArrayInputStream(
        PlaytestPictures.miniMap(
          city,
          state,
          mode = mode,
          railsCountAsRoads = railsCountAsRoads,
        )
      )
    )

  @Test
  fun crossesAWeakPointInWhite() {
    val drawn = render(CityLocation(7, WIRE_ROW))

    assertThat(drawn.getRGB(MIDDLE_X, MIDDLE_Y)).isEqualTo(WHITE)
  }

  @Test
  fun outlinesTheCrossInBlack() {
    val drawn = render(CityLocation(7, WIRE_ROW))

    assertThat(drawn.getRGB(MIDDLE_X, MIDDLE_Y - 4)).isEqualTo(BLACK)
  }

  @Test
  fun keepsTheCrossAtTheBorderInsideThePicture() {
    val drawn = render(CityLocation(0, 0))

    assertThat(drawn.getRGB(4, 4)).isEqualTo(WHITE)
  }

  @Test
  fun drawsTheModernPowerMapWithItsWeakPoint() {
    val drawn = playtestPicture(poweredMap(), MapState.POWER_OVERLAY, GameMode.MODERN)

    assertThat(GoldenImage.blended("minimap-power_weak_point").mismatch(drawn)).isEmpty()
  }

  @Test
  fun marksNothingInTheClassicPlaytestPicture() {
    val drawn = playtestPicture(poweredMap(), MapState.POWER_OVERLAY, GameMode.CLASSIC)

    assertThat(drawn.getRGB(MIDDLE_X, MIDDLE_Y)).isNotEqualTo(WHITE)
  }

  @Test
  fun drawsTheModernTrafficMapWithItsWeakPoint() {
    val drawn = playtestPicture(roadMap(), MapState.TRAFFIC_OVERLAY, GameMode.MODERN)

    assertThat(GoldenImage.blended("minimap-traffic_weak_point").mismatch(drawn)).isEmpty()
  }

  @Test
  fun crossesTheWeakRoadWhileTheRailDoesNotCount() {
    val drawn = playtestPicture(roadMap(), MapState.TRAFFIC_OVERLAY, GameMode.MODERN)

    assertThat(drawn.getRGB(ROAD_X, ROAD_Y)).isEqualTo(WHITE)
  }

  @Test
  fun leavesTheWeakRoadUncrossedWhileARailCounts() {
    val drawn =
      playtestPicture(
        roadMap(rail = true),
        MapState.TRAFFIC_OVERLAY,
        GameMode.MODERN,
        railsCountAsRoads = true,
      )

    assertThat(drawn.getRGB(ROAD_X, ROAD_Y)).isNotEqualTo(WHITE)
  }
}
