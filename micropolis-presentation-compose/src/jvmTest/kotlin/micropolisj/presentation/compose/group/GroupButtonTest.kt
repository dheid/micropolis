package micropolisj.presentation.compose.group

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.compose.highscore.AllPlayers
import micropolisj.presentation.compose.highscore.showBothViews
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The way from the view of all players to the dialog of the group. */
@OptIn(ExperimentalTestApi::class)
class GroupButtonTest {
  private var opened = 0

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun openedFrom(players: AllPlayers) = runComposeUiTest {
    showBothViews(players, onGroup = { opened++ })
    onNodeWithText("All Players").performClick()

    onNodeWithText("My Group…").performClick()
  }

  @Test
  fun opensTheGroupFromTheLists() {
    openedFrom(AllPlayers())

    assertThat(opened).isEqualTo(1)
  }

  @Test
  fun opensTheGroupBeforeTheListsAreAllowed() {
    openedFrom(AllPlayers(on = false))

    assertThat(opened).isEqualTo(1)
  }
}
