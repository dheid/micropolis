package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.FilterValue
import micropolisj.foundation.view.ValueRange
import micropolisj.foundation.view.ZoneFilter
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MINIMUM = "Crime Rate, Minimum"
private const val MAXIMUM = "Crime Rate, Maximum"

@OptIn(ExperimentalTestApi::class)
class ZoneFilterScreenTest {
  private val model = MiniMapModel(goldenMap(Listeners()), FakeViewport())

  private fun ComposeUiTest.show(state: MapState = MapState.FILTER_OVERLAY) {
    model.select(state)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        // as in the side panel, which is narrow and scrolls
        Column(Modifier.width(340.dp).verticalScroll(rememberScrollState())) {
          MiniMapScreen(model)
        }
      }
    }
  }

  private fun ComposeUiTest.moveSlider(name: String, value: Float) {
    onNodeWithContentDescription(name).performSemanticsAction(SemanticsActions.SetProgress) {
      it(value)
    }
  }

  private fun ComposeUiTest.pixels(): List<Int> {
    val map = onNodeWithContentDescription("Mini Map").captureToImage().toPixelMap()
    return map.buffer.toList()
  }

  private fun crime() = model.filter.range(FilterValue.CRIME)

  @Test
  fun offersTheSlidersOnTheZoneFilterMap() = runComposeUiTest {
    show()

    onNodeWithContentDescription(MINIMUM).assertExists()
  }

  @Test
  fun isChosenAmongTheOverlays() = runComposeUiTest {
    show(MapState.CRIME_OVERLAY)

    onNodeWithTag("minimap.choice").performClick()
    onNodeWithText("Zone Filter").performScrollTo().performClick()

    assertThat(model.state).isEqualTo(MapState.FILTER_OVERLAY)
  }

  @Test
  fun offersNoSlidersOnAnotherMap() = runComposeUiTest {
    show(MapState.ALL)

    onNodeWithContentDescription(MINIMUM).assertDoesNotExist()
  }

  @Test
  fun raisesTheMinimumWithItsSlider() = runComposeUiTest {
    show()

    moveSlider(MINIMUM, 100f)

    assertThat(crime()).isEqualTo(ValueRange(100, 250))
  }

  @Test
  fun lowersTheMaximumWithItsSlider() = runComposeUiTest {
    show()

    moveSlider(MAXIMUM, 200f)

    assertThat(crime()).isEqualTo(ValueRange(0, 200))
  }

  @Test
  fun movesASliderWithTheArrowKeys() = runComposeUiTest {
    show()
    val minimum = onNodeWithContentDescription(MINIMUM)
    minimum.performScrollTo()
    minimum.performSemanticsAction(SemanticsActions.RequestFocus)

    minimum.performKeyInput { pressKey(Key.DirectionRight) }

    assertThat(crime().minimum()).isPositive()
  }

  @Test
  fun namesARangeThatLetsEverythingThrough() = runComposeUiTest {
    show()

    onNodeWithText("Crime Rate: Any").assertExists()
  }

  @Test
  fun namesARangeWithBothBounds() = runComposeUiTest {
    model.filter = ZoneFilter.open().with(FilterValue.CRIME, ValueRange(40, 200))
    show()

    onNodeWithText("Crime Rate: 40–200").assertExists()
  }

  @Test
  fun namesARangeThatIsOpenUpwards() = runComposeUiTest {
    model.filter = ZoneFilter.open().with(FilterValue.CRIME, ValueRange(40, 250))
    show()

    onNodeWithText("Crime Rate: 40+").assertExists()
  }

  @Test
  fun namesARangeThatIsSwitchedOff() = runComposeUiTest {
    model.filter = ZoneFilter.open().with(FilterValue.CRIME, ValueRange(200, 40))
    show()

    onNodeWithText("Crime Rate: Any").assertExists()
  }

  @Test
  fun showsEverythingAgainOnRequest() = runComposeUiTest {
    model.filter = ZoneFilter.open().with(FilterValue.CRIME, ValueRange(40, 200))
    show()

    onNodeWithText("Show All").performScrollTo()
    onNodeWithText("Show All").performClick()

    assertThat(model.filter).isEqualTo(ZoneFilter.open())
  }

  @Test
  fun drawsTheMapAgainForAChangedFilter() = runComposeUiTest {
    show()
    val everything = pixels()

    model.filter = ZoneFilter.open().with(FilterValue.LAND_VALUE, ValueRange(250, 250))
    model.filter = model.filter.with(FilterValue.CRIME, ValueRange(1, 1))
    waitForIdle()

    assertThat(pixels()).isNotEqualTo(everything)
  }
}
