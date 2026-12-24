package micropolisj.presentation.compose.query

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.ZoneStatus
import micropolisj.gameplay.view.ZoneCause
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")

/**
 * Renders the card of a zone that does not grow off screen and keeps the pictures in
 * `build/reports/compose-shots/`, so that a pull request can show them without starting the game.
 */
class QueryCardTripCausesTest {
  private fun answer(cause: ZoneCause): ZoneAnswer {
    val zone = ZoneStatus()
    val tile =
      if (cause == ZoneCause.LAND_VALUE_LIMITS_SIZE) TileConstants.CZB else TileConstants.RESCLR
    zone.building = TileConstants.getDescriptionNumber(tile.code)
    zone.popDensity = 1
    zone.landValue = 6
    zone.crimeLevel = 9
    zone.pollution = 13
    zone.growthRate = 17
    zone.causes = listOf(cause)
    return ZoneAnswer.forZone(4, 3, zone, GameOptions.defaults())
  }

  private fun render(cause: ZoneCause): ByteArray {
    val scene =
      ImageComposeScene(width = 540, height = 300, density = Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          MicropolisTheme(InterfaceTheme.LIGHT) { QueryCard(answer(cause), {}) }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "query-card-${cause.name.lowercase()}.png").writeBytes(png)
    return png
  }

  @Test
  fun drawsTheCardOfAZoneWithoutARoad() {
    assertThat(render(ZoneCause.NO_ROAD)).isNotEmpty()
  }

  @Test
  fun drawsTheCardOfAZoneWithoutADestination() {
    assertThat(render(ZoneCause.NO_DESTINATION_IN_REACH)).isNotEmpty()
  }

  @Test
  fun drawsTheCardOfAShopThatItsLandValueHoldsBack() {
    assertThat(render(ZoneCause.LAND_VALUE_LIMITS_SIZE)).isNotEmpty()
  }

  @Test
  fun drawsTheCardOfHousesInASparseNeighborhood() {
    assertThat(render(ZoneCause.SPARSE_NEIGHBORHOOD)).isNotEmpty()
  }
}
