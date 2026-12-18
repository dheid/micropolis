package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Test

/** The sample city dialog is as large as its window, however many cities there are. */
@OptIn(ExperimentalTestApi::class)
class SampleCityContentSizeTest {
  @Test
  fun keepsTheOpenButtonInTheDialogOfALongList() = runComposeUiTest {
    val cities = List(CITY_COUNT) { SampleCityItem("City $it", "Description") }
    setContent {
      Box(Modifier.size(620.dp, 560.dp)) {
        SampleCityContent(
          cities,
          SampleCityTexts("Sample cities", "Map Preview", "Open", "Cancel"),
          {},
          {},
        ) {
          Text("map")
        }
      }
    }

    onNodeWithText("Open").assertIsDisplayed()
  }

  private companion object {
    const val CITY_COUNT = 30
  }
}
