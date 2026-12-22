package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.TripShare
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.dialog.writeRoots
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Draws the evaluation of a modern city whose trips arrived 87 % after 80 % the year before, as
 * `evaluation-trips.png` in `build/reports/compose-shots/modes/`.
 */
@OptIn(ExperimentalTestApi::class)
class EvaluationTripsShotTest {
  private val city = City(Random(1))

  @Test
  fun drawsTheShareOfTheTripsThatArrive() {
    var files = listOf<File>()
    runComposeUiTest {
      val model = EvaluationModel(city.evaluation, { 1 }, TripShare(FakeTrips(87, 80), { true }))
      setContent {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
            Box(Modifier.width(300.dp)) { EvaluationScreen(model, city.cityEvents) }
          }
        }
      }
      files = writeRoots("evaluation-trips")
    }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }
}
