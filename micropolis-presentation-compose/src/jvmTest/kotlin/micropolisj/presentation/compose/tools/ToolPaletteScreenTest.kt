package micropolisj.presentation.compose.tools

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.setting.Tunable
import micropolisj.gameplay.setting.Tuning
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ToolPaletteScreenTest {
  private val chosen = mutableListOf<MicropolisTool?>()
  private val model = ToolPaletteModel { chosen.add(it) }

  @Test
  fun aClickChoosesTheToolInTheModel() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { ToolPaletteScreen(model) }
    }

    onNodeWithContentDescription("Bulldozer").performClick()

    assertThat(chosen).containsExactly(MicropolisTool.BULLDOZER)
  }

  @Test
  fun marksTheToolThatTheModelHolds() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { ToolPaletteScreen(model) }
    }
    model.select(MicropolisTool.ROADS)
    waitForIdle()

    onNodeWithContentDescription("Roads").assertIsSelected()
  }

  @Test
  fun theDescriptionOfAToolWithAKeyNamesTheKeyLast() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { ToolPaletteScreen(model) }
    }

    onNodeWithContentDescription("Roads")
      .assert(
        SemanticsMatcher.expectValue(
          SemanticsProperties.StateDescription,
          "Build Roads ($10) · Hold R",
        )
      )
  }

  @Test
  fun theDescriptionOfAToolWithoutAKeyHasNoKey() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { ToolPaletteScreen(model) }
    }

    onNodeWithContentDescription("Residential")
      .assert(
        SemanticsMatcher.expectValue(
          SemanticsProperties.StateDescription,
          "Zone Residential ($100)",
        )
      )
  }

  @Test
  fun showsAChangedPriceOfTheCityAtOnce() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { ToolPaletteScreen(model) }
    }

    model.offer(
      City(Random(1))
        .settings
        .options
        .withMode(GameMode.MODERN)
        .withTuning(Tuning(mapOf(Tunable.ROAD_COST to 1500)))
    )
    waitForIdle()

    onNodeWithContentDescription("Roads")
      .assert(
        SemanticsMatcher.expectValue(
          SemanticsProperties.StateDescription,
          "Build Roads ($1,500) · Hold R",
        )
      )
  }
}
