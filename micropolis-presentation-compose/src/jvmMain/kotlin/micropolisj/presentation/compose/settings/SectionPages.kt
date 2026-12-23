package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * Shows the [page] of the section [chosen] at the height of the tallest one, so that the dialog
 * keeps its size when the player moves between the sections, in every language. Where that is more
 * than the [room] of the screen, a lower page fills the room only and a taller one scrolls with the
 * dialog. The other pages are measured only: they are not drawn and take no focus, and a screen
 * reader does not find them.
 */
@Composable
internal fun SectionPages(
  chosen: SettingsSection,
  room: Dp,
  modifier: Modifier = Modifier,
  page: @Composable (SettingsSection) -> Unit,
) {
  Layout(
    {
      SettingsSection.entries.forEach { section ->
        Box(if (section == chosen) Modifier else Modifier.clearAndSetSemantics {}) { page(section) }
      }
    },
    modifier,
  ) { pages, constraints ->
    val measured = pages.map {
      it.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
    }
    val shown = measured[chosen.ordinal]
    val tallest = measured.maxOf { it.height }
    layout(shown.width, maxOf(shown.height, minOf(tallest, room.roundToPx()))) {
      shown.place(0, 0)
    }
  }
}
