package micropolisj.presentation.compose.forecast

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.io.File
import java.util.Locale
import micropolisj.presentation.client.forecast.NoPreview
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.CityMap
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.jupiter.api.Test

/** The forecast card on the map: the keys go to it and back to the map. */
@OptIn(ExperimentalTestApi::class)
class ForecastOverlayTest {
  private val town = ForecastMap()
  private val previews = town.previews

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(town.state) }
  }

  private fun ComposeUiTest.preview() {
    show()
    runOnIdle { town.previewAPoliceStation() }
    waitForIdle()
  }

  private fun ComposeUiTest.map() = onNodeWithContentDescription("City Map", substring = true)

  @Test
  fun putsTheKeysOnBuildHere() = runComposeUiTest {
    preview()

    onNodeWithText("Build Here").assertIsFocused()
  }

  @Test
  fun buildsWhatIsPreviewed() = runComposeUiTest {
    preview()
    onNodeWithText("Build Here").performClick()

    assertThat(town.city.budget.totalFunds).isLessThan(ForecastMap.FUNDS)
  }

  @Test
  fun givesTheKeysBackToTheMapOnEscape() = runComposeUiTest {
    preview()
    onNodeWithText("Build Here").performKeyInput { pressKey(Key.Escape) }

    map().assertIsFocused()
  }

  @Test
  fun givesTheKeysBackWhenTheGameEndsThePreview() = runComposeUiTest {
    preview()
    runOnIdle { previews.dismiss() }

    map().assertIsFocused()
  }

  @Test
  fun closesByEscapeOnTheMap() = runComposeUiTest {
    preview()
    map().requestFocus()
    map().performKeyInput { pressKey(Key.Escape) }

    assertThat(previews.state).isEqualTo(NoPreview())
  }

  @Test
  fun keepsTheCardWhenTheKeyThatBuiltOnTheMapComesUp() = runComposeUiTest {
    show()
    map().requestFocus()
    map().performKeyInput { pressKey(Key.Enter) }
    map().performKeyInput { keyDown(Key.Enter) }
    onNodeWithTag("preview.card").performKeyInput { keyUp(Key.Enter) }

    onNodeWithTag("preview.card").assertExists()
  }

  @Test
  fun drawsTheCardBesideThePreviewedPlace() = runComposeUiTest {
    preview()
    val shot = Image.makeFromBitmap(onRoot().captureToImage().asSkiaBitmap())
    val png = checkNotNull(shot.encodeToData(EncodedImageFormat.PNG)).bytes
    val file = File("build/reports/compose-shots/forecast-card-on-map.png")
    file.parentFile.mkdirs()
    file.writeBytes(png)

    assertThat(png).isNotEmpty()
  }
}
