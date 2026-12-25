package micropolisj.presentation.compose.newcity

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Random
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FOUND = "Found City on This Map"
private const val OWN = "own"
private const val WEEKLY = "weekly"
private const val WAIT = 10_000L

/** The "new city" dialog while the map of the week is still on its way. */
@OptIn(ExperimentalTestApi::class)
class NewCityWeeklyPendingTest {
  private val founded = mutableListOf<String>()
  private val arrives = CountDownLatch(1)

  private fun ComposeUiTest.chooseTheWeek() {
    val chooser =
      NewCityChooser(
        GeneratedMaps(
          { City(Random(1)) },
          { GameMode.MODERN },
          { _, _ -> founded.add(OWN) },
          { 1L },
        ),
        0,
        true,
      ) {}
    val done = CompletableFuture.completedFuture(true)
    val weekly =
      weeklyOffer(
        cities = {
          arrives.await()
          City(Random(1))
        },
        onPlay = { founded.add(WEEKLY) },
      )
    val parts =
      NewCityParts(
        chooser,
        true,
        NewCityActions({}, {}, {}, { done }, {}),
        NewCityTutorial(false, emptyList(), 0),
        emptyList(),
        { done },
        { false },
        weekly,
        challengeOffer(),
      ) {
        0
      }
    setContent { NewCityScreen(parts) }
    press("Map of the Week")
  }

  private fun ComposeUiTest.press(label: String) =
    onNode(hasText(label) and hasClickAction()).performClick()

  @Test
  fun foundsNoOtherMapMeanwhile() = runComposeUiTest {
    chooseTheWeek()

    press(FOUND)

    assertThat(founded).isEmpty()
    arrives.countDown()
  }

  @Test
  fun foundsTheMapOfTheWeekOnceItIsThere() = runComposeUiTest {
    chooseTheWeek()
    press(FOUND)

    arrives.countDown()
    waitUntil(timeoutMillis = WAIT) { founded.isNotEmpty() }

    assertThat(founded).containsExactly(WEEKLY)
  }

  @Test
  fun leadsBackMeanwhile() = runComposeUiTest {
    chooseTheWeek()

    press("Back to New Maps")

    onNodeWithText("Map 1").assertExists()
    arrives.countDown()
  }
}
