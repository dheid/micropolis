package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The line below the framed map: the number of a new map, the dates of a recent city. */
@OptIn(ExperimentalTestApi::class)
class NewCityCaptionTest {
  private var selected by mutableStateOf(-1)

  private fun ComposeUiTest.show() = setContent {
    NewCityContent(
      NewCityView(
        0,
        false,
        false,
        "",
        false,
        RECENT,
        selected,
        mapNumber = 3,
        mapName = "Lakeview",
      ),
      TEXTS,
      NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {}),
      cityPreview = { Box(Modifier.size(360.dp, 300.dp)) },
    ) {
      Box(Modifier.size(360.dp, 300.dp))
    }
  }

  @Test
  fun numbersTheNewMap() = runComposeUiTest {
    show()

    onNodeWithText("Map 3").assertExists()
  }

  @Test
  fun doesNotNumberARecentCity() = runComposeUiTest {
    selected = 0
    show()

    onNodeWithText("Map 3").assertDoesNotExist()
  }

  @Test
  fun announcesAChangedNumber() = runComposeUiTest {
    show()

    onNodeWithText("Map 3")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun keepsTheCaptionInPlaceForARecentCity() = runComposeUiTest {
    show()
    val ofNewMap = onNodeWithText("Map 3").getBoundsInRoot().top

    selected = 0

    assertThat(onNodeWithText("Saved Today, 14:32 · Mar 3338").getBoundsInRoot().top)
      .isEqualTo(ofNewMap)
  }

  @Test
  fun namesTheCityOfTheNewMap() = runComposeUiTest {
    show()

    onNodeWithText("Lakeview").assertExists()
  }
}
