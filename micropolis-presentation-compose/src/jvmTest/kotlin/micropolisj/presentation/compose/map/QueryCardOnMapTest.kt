package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.function.Consumer
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneExplanation
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.client.query.ZoneMeasure
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The answer of a query opens as a card on the map, beside its place, and closes again. */
@OptIn(ExperimentalTestApi::class)
class QueryCardOnMapTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
  private val answer =
    ZoneAnswer(
      4,
      3,
      "Industrial",
      java.util.List.of(ZoneLevel(ZoneMeasure.CRIME, "Crime", "Dangerous", 4)),
      java.util.List.of(),
      java.util.List.of(),
      java.util.List.of(),
      "",
      ZoneDistrict.NONE,
    )

  init {
    val view = state.view
    val tools = RecordingTools()
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, { true }, {})
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
  }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
  }

  @Test
  fun showsTheAnswerOnTheMap() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }

    onNodeWithText("Dangerous").assertExists()
  }

  @Test
  fun showsTheCauseWithWhatToDoAboutIt() = runComposeUiTest {
    show()
    runOnIdle {
      state.query.show(
        ZoneAnswer(
          4,
          3,
          "Residential",
          java.util.List.of(),
          java.util.List.of(ZoneExplanation("No power reaches this zone.", "Build a power plant.")),
          java.util.List.of(),
          java.util.List.of(),
          "",
          ZoneDistrict.NONE,
        )
      )
    }

    onNodeWithText("Build a power plant.").assertExists()
  }

  @Test
  fun putsTheCardBesideThePlace() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }

    val card = onNodeWithTag("query.card").fetchSemanticsNode().boundsInRoot
    assertThat(card.left).isGreaterThan(5f * TILE * density.density)
  }

  @Test
  fun showsAPictureOfThePlace() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }
    onNodeWithTag("query.picture").assertExists()
  }

  @Test
  fun closesByItsButton() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }
    onNodeWithContentDescription("Close").performClick()

    assertThat(state.query.answer()).isEmpty()
  }

  @Test
  fun closesByEscapeOnTheMap() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }
    onNodeWithContentDescription("City Map").requestFocus()
    onNodeWithContentDescription("City Map").performKeyInput { pressKey(Key.Escape) }

    assertThat(state.query.answer()).isEmpty()
  }

  @Test
  fun staysWhileThePointerOnlyMovesOverTheMap() = runComposeUiTest {
    show()
    runOnIdle { state.query.show(answer) }
    onNodeWithContentDescription("City Map").performMouseInput { moveTo(Offset(400f, 400f)) }

    assertThat(state.query.answer()).isPresent()
  }
}
