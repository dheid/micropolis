package micropolisj.presentation.compose

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val CITIES =
  listOf(
    SampleCityItem("Bruce", "Bruce description."),
    SampleCityItem("Kyoto", "Kyoto description."),
    SampleCityItem("Senri", "Senri description."),
  )
private val CITY_TEXTS = SampleCityTexts("Sample cities", "Map Preview", "Open", "Cancel")

@OptIn(ExperimentalTestApi::class)
class SampleCityContentTest {
  private val opened = mutableListOf<Int>()
  private val cancelled = mutableListOf<String>()

  private fun ComposeUiTest.show() = setContent {
    SampleCityContent(CITIES, CITY_TEXTS, { opened.add(it) }, { cancelled.add("cancel") }) {
      Text("map of ${CITIES[it].title}")
    }
  }

  @Test
  fun showsTheFirstCityWhenItOpens() = runComposeUiTest {
    show()

    onNodeWithText("Bruce description.").assertIsDisplayed()
  }

  @Test
  fun choosingACityShowsItsDescriptionAndMap() = runComposeUiTest {
    show()

    onNodeWithText("Kyoto").performClick()

    onNodeWithText("Kyoto description.").assertIsDisplayed()
    onNodeWithText("map of Kyoto").assertIsDisplayed()
  }

  @Test
  fun arrowKeysMoveThroughTheList() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Sample cities").performKeyInput {
      pressKey(Key.DirectionDown)
      pressKey(Key.DirectionDown)
    }

    onNodeWithText("Senri description.").assertIsDisplayed()
  }

  @Test
  fun enterOpensTheChosenCity() = runComposeUiTest {
    show()
    onNodeWithContentDescription("Sample cities").performKeyInput {
      pressKey(Key.DirectionDown)
      pressKey(Key.Enter)
    }

    assertThat(opened).containsExactly(1)
  }

  @Test
  fun aDoubleClickOpensThatCity() = runComposeUiTest {
    show()

    onNodeWithText("Senri").performTouchInput { doubleClick() }

    assertThat(opened).containsExactly(2)
  }

  @Test
  fun theOpenButtonOpensTheChosenCity() = runComposeUiTest {
    show()
    onNodeWithText("Kyoto").performClick()

    onNodeWithText("Open").performClick()

    assertThat(opened).containsExactly(1)
  }

  @Test
  fun escapeCancels() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Sample cities").performKeyInput { pressKey(Key.Escape) }

    assertThat(cancelled).hasSize(1)
  }

  @Test
  fun theCancelButtonCancels() = runComposeUiTest {
    show()

    onNodeWithText("Cancel").performClick()

    assertThat(cancelled).hasSize(1)
  }

  @Test
  fun namesTheMapForScreenReaders() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Map Preview").assertIsDisplayed()
  }
}
