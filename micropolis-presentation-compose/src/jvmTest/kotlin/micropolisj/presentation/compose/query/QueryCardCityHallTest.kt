package micropolisj.presentation.compose.query

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

/** The card of a query on the city hall says that the evaluation was opened. */
@OptIn(ExperimentalTestApi::class)
class QueryCardCityHallTest {
  @Test
  fun saysThatTheEvaluationWasOpened() = runComposeUiTest {
    val answer =
      ZoneAnswer(4, 3, "City Hall", listOf(), listOf(), listOf(), listOf(), "", ZoneDistrict.NONE)
        .withEvaluationOpened()
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(InterfaceTheme.LIGHT) { QueryCard(answer, {}) }
      }
    }

    onNodeWithText("The evaluation was opened.").assertExists()
  }
}
