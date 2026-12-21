package micropolisj.presentation.compose.rules

import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import java.io.File
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

/** Saves the rules dialog as pictures for the maintainer and the play check. */
@OptIn(ExperimentalTestApi::class)
class RulesShotTest {
  // the rules a new modern city starts with in the pictures: some on, some off
  private val some =
    setOf(
      CityRule.VISITS_DRIVE_GROWTH,
      CityRule.CHEAPEST_ROUTES,
      CityRule.CONGESTION_COSTS,
      CityRule.RAILS_COUNT_AS_ROADS,
      CityRule.DECAYING_POWER_CROSSINGS,
      CityRule.ROAD_BOUND_COVERAGE,
      CityRule.EXACT_QUERY_NAMES,
      CityRule.EARTHQUAKE_NOTICE,
      CityRule.GAUSSIAN_POLLUTION,
    )

  private fun ComposeUiTest.save(name: String): Int {
    val image = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
    val png = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))
    val shots = File("build/reports/compose-shots").apply { mkdirs() }
    File(shots, "$name.png").writeBytes(png.bytes)
    return png.size
  }

  @Test
  fun drawsTheGrowthGroup() = runComposeUiTest {
    showRules(rules = some)

    assertThat(save("rules-growth")).isGreaterThan(0)
  }

  @Test
  fun drawsTheDisastersGroup() = runComposeUiTest {
    showRules(rules = some)
    onNode(hasText("Disasters") and isSelectable()).performClick()

    assertThat(save("rules-disasters")).isGreaterThan(0)
  }

  @Test
  fun drawsASearch() = runComposeUiTest {
    showRules(rules = some)
    onNodeWithContentDescription("Search All Rules").performTextInput("fire")

    assertThat(save("rules-search")).isGreaterThan(0)
  }

  @Test
  fun drawsTheGrowthGroupInTheDarkTheme() = runComposeUiTest {
    showRules(rules = some, theme = InterfaceTheme.DARK)

    assertThat(save("rules-growth-dark")).isGreaterThan(0)
  }
}
