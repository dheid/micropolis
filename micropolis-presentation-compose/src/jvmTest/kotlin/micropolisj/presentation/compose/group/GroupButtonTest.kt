package micropolisj.presentation.compose.group

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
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

  @Test
  fun opensTheGroupFromTheChoiceOfAGroup() = runComposeUiTest {
    showBothViews(AllPlayers(), onGroup = { opened++ })
    onNodeWithText("All Players").performClick()

    onNodeWithContentDescription("Group: Everybody").performClick()
    onNodeWithText("My Group…").performClick()

    assertThat(opened).isEqualTo(1)
  }

  @Test
  fun opensTheGroupBeforeTheListsAreAllowed() = runComposeUiTest {
    showBothViews(AllPlayers(on = false), onGroup = { opened++ })
    onNodeWithText("All Players").performClick()

    onNodeWithText("My Group…").performClick()

    assertThat(opened).isEqualTo(1)
  }
}
