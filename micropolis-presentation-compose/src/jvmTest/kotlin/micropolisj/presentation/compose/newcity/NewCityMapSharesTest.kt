package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val SHARES = MapShares(18, 11, 71)

private val LONG_TEXTS =
  TEXTS.copy(water = "Lakes and wide rivers", forest = "Deep old forests", land = "Open flat land")

/** The bar and legend below the number of a new map. */
@OptIn(ExperimentalTestApi::class)
class NewCityMapSharesTest {
  private fun ComposeUiTest.show(
    shares: MapShares? = SHARES,
    selected: Int = -1,
    texts: NewCityTexts = TEXTS,
  ) = setContent {
    NewCityContent(
      NewCityView(0, false, false, "", false, RECENT, selected, shares = shares),
      texts,
      NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {}),
      cityPreview = { Box(Modifier.size(300.dp, 200.dp)) },
    ) {
      Box(Modifier.size(300.dp, 200.dp))
    }
  }

  @Test
  fun namesEveryShareWithItsNumberInOneNode() = runComposeUiTest {
    show()

    onNodeWithText("Water 18%").assertTextEquals("Water 18%", "Forest 11%", "Land 71%")
  }

  @Test
  fun announcesChangedShares() = runComposeUiTest {
    show()

    onNodeWithText("Water 18%")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun namesAShareOfNothing() = runComposeUiTest {
    show(MapShares(0, 0, 100))

    onNodeWithText("Water 0%").assertTextEquals("Water 0%", "Forest 0%", "Land 100%")
  }

  @Test
  fun showsNoLegendWithoutShares() = runComposeUiTest {
    show(shares = null)

    onAllNodesWithText("Water", substring = true).assertCountEquals(0)
  }

  @Test
  fun showsNoLegendForARecentCity() = runComposeUiTest {
    show(selected = 0)

    onAllNodesWithText("Water", substring = true).assertCountEquals(0)
  }

  @Test
  fun keepsALongLegendWithinTheMap() = runComposeUiTest {
    show(texts = LONG_TEXTS)

    val map = onNodeWithContentDescription("Map Preview").getBoundsInRoot()
    val legend = onNodeWithText("Deep old forests 11%", substring = true).getBoundsInRoot()

    assertThat(legend.right).isLessThanOrEqualTo(map.right)
  }

  @Test
  fun wrapsALongLegendOntoMoreLines() = runComposeUiTest {
    show(texts = LONG_TEXTS)

    val legend = onNodeWithText("Deep old forests 11%", substring = true).getBoundsInRoot()

    assertThat(legend.bottom - legend.top).isGreaterThan(30.dp)
  }
}
