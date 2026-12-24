package micropolisj.presentation.compose.query

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.ZoneStatus
import micropolisj.gameplay.view.TrafficCourse
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val ROAD = 7
private const val HEAVY = 3
private const val JAMMED = 4
private val SHOTS = File("build/reports/compose-shots")

/**
 * Renders the card of a road with traffic off screen and keeps the pictures in
 * `build/reports/compose-shots/`, so that a pull request can show them without starting the game.
 */
class QueryCardTrafficTest {
  private fun answer(traffic: Int, course: TrafficCourse): ZoneAnswer {
    val zone = ZoneStatus()
    zone.building = ROAD
    zone.popDensity = 1
    zone.landValue = 6
    zone.crimeLevel = 9
    zone.pollution = 13
    zone.growthRate = 18
    zone.traffic = traffic
    zone.trafficCourse = course
    return ZoneAnswer.forZone(4, 3, zone, GameOptions.defaults())
  }

  private fun render(traffic: Int, course: TrafficCourse = TrafficCourse.STEADY): ByteArray {
    val scene =
      ImageComposeScene(width = 540, height = 260, density = Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          MicropolisTheme(InterfaceTheme.LIGHT) { QueryCard(answer(traffic, course), {}) }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "query-card-traffic-$traffic-${course.name.lowercase()}.png").writeBytes(png)
    return png
  }

  @Test
  fun drawsTheCardOfAHeavilyUsedRoad() {
    assertThat(render(HEAVY)).isNotEmpty()
  }

  @Test
  fun drawsTheCardOfARoadWhoseTrafficRises() {
    assertThat(render(HEAVY, TrafficCourse.RISING)).isNotEmpty()
  }

  @Test
  fun drawsTheCardOfAJammedRoad() {
    assertThat(render(JAMMED)).isNotEmpty()
  }
}
