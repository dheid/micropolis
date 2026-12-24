package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.function.Consumer
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.CityRect
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.DragPan
import micropolisj.presentation.client.map.MapCursor
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapPointer
import micropolisj.presentation.client.map.MapWheel
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneAnswers
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.client.query.ZoneLevel
import micropolisj.presentation.client.query.ZoneMeasure
import micropolisj.presentation.client.setting.WheelMode
import micropolisj.presentation.client.tool.ReachKind
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** What a screen reader gets from the map: its role and the tile under the keyboard cursor. */
@OptIn(ExperimentalTestApi::class)
class MapSemanticsTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  init {
    val view = state.view
    val tools = RecordingTools()
    val cursor = MapCursor(view, tools)
    val pie = PieMenu(view, StoppedTimer, { false }, { true }, {})
    val pointer =
      MapPointer(view, tools, cursor, DragPan(view) { false }, state.tools::hideCursor, pie)
    val wheel = MapWheel({ WheelMode.ZOOM }, { _, _, _ -> }, view)
    state.input = MapInput(pointer, wheel, cursor, pie, cursor::show, Consumer { it.run() })
    state.zoneAnswers = ZoneAnswers { x, y ->
      ZoneAnswer(
        x,
        y,
        "Park",
        java.util.List.of(ZoneLevel(ZoneMeasure.CRIME, "Crime", "Safe", 1)),
        java.util.List.of(),
        java.util.List.of(),
        java.util.List.of(),
        "",
        ZoneDistrict.NONE,
      )
    }
  }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
  }

  private fun ComposeUiTest.placeCursor(x: Int, y: Int) = runOnIdle {
    state.tools.showCursor(CityRect(x, y, 1, 1), null, java.util.Set.of())
  }

  @Test
  fun isAPictureForAScreenReader() = runComposeUiTest {
    show()

    onNodeWithTag("map").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
  }

  @Test
  fun tellsTheTileUnderTheCursorOfAFocusedMap() = runComposeUiTest {
    show()
    onNodeWithTag("map").requestFocus()
    placeCursor(4, 3)

    onNodeWithTag("map")
      .assertContentDescriptionEquals("City Map. Cursor at column 4, row 3: Park. Crime: Safe")
  }

  @Test
  fun endsWithTheNumberOfRoadTilesAStationWouldReach() = runComposeUiTest {
    show()
    onNodeWithTag("map").requestFocus()
    placeCursor(4, 3)
    runOnIdle {
      state.tools.showReach(ReachKind.ROADS, setOf(CityLocation(1, 2), CityLocation(2, 2)))
    }

    onNodeWithTag("map")
      .assertContentDescriptionEquals(
        "City Map. Cursor at column 4, row 3: Park. Crime: Safe, reaches 2 road tiles"
      )
  }

  @Test
  fun endsWithTheNumberOfZonesATrainStationWouldServe() = runComposeUiTest {
    show()
    onNodeWithTag("map").requestFocus()
    placeCursor(4, 3)
    runOnIdle { state.tools.showReach(ReachKind.ZONES, setOf(CityLocation(1, 2))) }

    onNodeWithTag("map")
      .assertContentDescriptionEquals(
        "City Map. Cursor at column 4, row 3: Park. Crime: Safe, serves 1 zone"
      )
  }

  @Test
  fun tellsATileOfTheMapWhenAWideToolReachesBeyondItsEdge() = runComposeUiTest {
    show()
    onNodeWithTag("map").requestFocus()
    runOnIdle { state.tools.showCursor(CityRect(-1, -1, 3, 3), null, java.util.Set.of()) }

    onNodeWithTag("map")
      .assertContentDescriptionEquals("City Map. Cursor at column 0, row 0: Park. Crime: Safe")
  }

  @Test
  fun namesOnlyTheMapWhileTheCursorStandsBeyondItsEdge() = runComposeUiTest {
    show()
    onNodeWithTag("map").requestFocus()
    placeCursor(state.view.columns, state.view.rows)

    onNodeWithTag("map").assertContentDescriptionEquals("City Map")
  }

  @Test
  fun staysSilentAboutTheTileWhileTheMapHasNoFocus() = runComposeUiTest {
    show()
    placeCursor(4, 3)

    onNodeWithTag("map").assertContentDescriptionEquals("City Map")
  }
}
