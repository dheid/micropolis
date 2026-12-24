package micropolisj.presentation.compose.query

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneExplanation
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.client.query.ZoneMeasure
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The card of a query compares the place with the averages of its district. */
@OptIn(ExperimentalTestApi::class)
class QueryCardDistrictTest {
  private fun answer(district: ZoneDistrict) =
    ZoneAnswer(
      4,
      3,
      "Residential",
      listOf(ZoneLevel(ZoneMeasure.CRIME, "Crime", "Safe", 1)),
      listOf(ZoneExplanation("The roads here are jammed.", "Add roads.")),
      listOf(),
      listOf(),
      "",
      district,
    )

  private val district =
    ZoneDistrict("District 3", listOf(ZoneLevel(ZoneMeasure.CRIME, "Crime", "Moderate", 3)))

  private fun ComposeUiTest.show(shown: ZoneDistrict, modifier: Modifier = Modifier) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      QueryCard(answer(shown), {}, modifier)
    }
  }

  @Test
  fun showsTheDistrictByItsNumber() = runComposeUiTest {
    show(district)
    onNodeWithText("District 3").assertExists()
  }

  @Test
  fun showsTheAverageBesideTheLevelOfThePlace() = runComposeUiTest {
    show(district)
    onNodeWithContentDescription("District 3: Moderate").assertExists()
  }

  @Test
  fun hasOnlyTheColumnOfThePlaceWithoutADistrict() = runComposeUiTest {
    show(ZoneDistrict.NONE)
    onNodeWithText("Here").assertDoesNotExist()
  }

  @Test
  fun namesTheColumnOfThePlaceBesideADistrict() = runComposeUiTest {
    show(district)
    onNodeWithText("Here").assertExists()
  }

  @Test
  fun tellsAScreenReaderWhyBesideACause() = runComposeUiTest {
    show(district)
    onNodeWithContentDescription("Why").assertExists()
  }

  @Test
  fun scrollsToTheEndInALowWindow() = runComposeUiTest {
    show(district, Modifier.height(60.dp))
    onNodeWithText("Add roads.").performScrollTo().assertIsDisplayed()
  }
}
