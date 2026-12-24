package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The card of a query names the district of the place and its averages in words. */
@OptIn(ExperimentalTestApi::class)
class QueryCardDistrictTest {
  private val answer =
    ZoneAnswer(
      4,
      3,
      "Residential",
      listOf(),
      listOf(),
      listOf(),
      listOf(),
      "",
      ZoneDistrict("District 3", listOf(ZoneLevel("Crime", "Moderate", 3, true))),
    )

  @Test
  fun showsTheDistrictByItsNumber() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { QueryCard(answer, {}) }
    }

    onNodeWithText("District 3").assertExists()
  }

  @Test
  fun scrollsToTheEndInALowWindow() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        QueryCard(answer, {}, Modifier.height(60.dp))
      }
    }

    onNodeWithText("Crime: Moderate").performScrollTo().assertIsDisplayed()
  }
}
