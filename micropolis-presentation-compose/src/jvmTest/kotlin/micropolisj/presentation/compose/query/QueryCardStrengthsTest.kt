package micropolisj.presentation.compose.query

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.ZoneStatus
import micropolisj.gameplay.view.ZoneCause
import micropolisj.gameplay.view.ZoneStrength
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")

/**
 * The card tells what is good about a place under a heading of its own; the pictures kept in
 * `build/reports/compose-shots/` show it without starting the game.
 */
@OptIn(ExperimentalTestApi::class)
class QueryCardStrengthsTest {
  private fun answer(causes: List<ZoneCause>, strengths: List<ZoneStrength>): ZoneAnswer {
    val zone = ZoneStatus()
    zone.building = TileConstants.getDescriptionNumber(TileConstants.RESCLR.code)
    zone.popDensity = 1
    zone.landValue = 6
    zone.crimeLevel = 9
    zone.pollution = 13
    zone.growthRate = 17
    zone.causes = causes
    zone.strengths = strengths
    return ZoneAnswer.forZone(4, 3, zone, GameOptions.defaults())
  }

  @Composable
  private fun Card(answer: ZoneAnswer, theme: InterfaceTheme) {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(theme) { QueryCard(answer, {}) }
    }
  }

  private fun render(name: String, theme: InterfaceTheme, answer: ZoneAnswer): ByteArray {
    val scene =
      ImageComposeScene(width = 540, height = 680, density = Density(1f)) {
        Card(answer, theme)
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, "query-card-$name-${theme.name.lowercase()}.png").writeBytes(png)
    return png
  }

  @Test
  fun listsTheStrengthsUnderTheirHeading() = runComposeUiTest {
    setContent {
      Card(answer(listOf(), listOf(ZoneStrength.WATER_NEARBY)), InterfaceTheme.LIGHT)
    }

    onNodeWithText("Water nearby raises the land value.").assertExists()
  }

  @Test
  fun showsNoHeadingWithoutStrengths() = runComposeUiTest {
    setContent { Card(answer(listOf(ZoneCause.NO_ROAD), listOf()), InterfaceTheme.LIGHT) }

    onNodeWithTag("query.strengths").assertDoesNotExist()
  }

  @Test
  fun drawsTheStrengthsAlone() {
    val answer = answer(listOf(), ZoneStrength.entries)

    assertThat(InterfaceTheme.entries.map { render("strengths", it, answer) }).allSatisfy {
      assertThat(it).isNotEmpty()
    }
  }

  @Test
  fun drawsTheStrengthsBelowTheCauses() {
    val answer =
      answer(listOf(ZoneCause.NO_ROAD, ZoneCause.SPARSE_NEIGHBORHOOD), ZoneStrength.entries)

    assertThat(InterfaceTheme.entries.map { render("causes-and-strengths", it, answer) })
      .allSatisfy { assertThat(it).isNotEmpty() }
  }
}
