package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

/** Each way to open a city says what it opens, read together with its button. */
@OptIn(ExperimentalTestApi::class)
class NewCityHintTest {
  private val view = NewCityView(0, false, false, "", false, emptyList(), -1)
  private val handlers = NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {})

  @Test
  fun readsTheHintWithEachOpenButton() = runComposeUiTest {
    setContent { NewCityContent(view, TEXTS, handlers) { Text("the map") } }

    listOf(
        TEXTS.load to TEXTS.loadHint,
        TEXTS.samples to TEXTS.samplesHint,
        TEXTS.scenarios to TEXTS.scenariosHint,
      )
      .forEach { (name, hint) -> onNode(hasText(name) and hasClickAction()).assert(hasText(hint)) }
  }
}
