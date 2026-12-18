package micropolisj.presentation.compose.tools

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.PixelImage
import micropolisj.presentation.compose.theme.MicropolisTheme

private val FOCUS_WIDTH = 2.dp

/**
 * One tool button: its [name] (also what a screen reader says), the [tip] that appears on hover and
 * on focus, its picture when unchosen ([icon]) and when [selected], and what a click does.
 */
public class ToolChoice(
  public val name: String,
  public val tip: String,
  public val icon: ImageBitmap,
  public val selectedIcon: ImageBitmap,
  public val selected: Boolean,
  public val onChoose: () -> Unit,
)

/**
 * The tool palette: the [rows] of buttons as a group of radio buttons, then the name of the chosen
 * tool ([chosenName]) and its price ([cost]), both empty for none.
 */
@Composable
public fun ToolPaletteContent(
  rows: List<List<ToolChoice>>,
  chosenName: String,
  cost: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Column(Modifier.selectableGroup()) {
      rows.forEach { row -> Row { row.forEach { ToolButton(it) } } }
    }
    Text(chosenName, Modifier.padding(top = MicropolisTheme.spacing.s))
    Text(cost)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolButton(tool: ToolChoice) {
  val tooltip = rememberTooltipState()
  var focused by remember { mutableStateOf(false) }
  // the tip also shows for the player who uses the keyboard
  LaunchedEffect(focused) { if (focused) tooltip.show() else tooltip.dismiss() }
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Right),
    tooltip = { PlainTooltip { Text(tool.tip) } },
    state = tooltip,
  ) {
    val ring =
      if (focused) Modifier.border(FOCUS_WIDTH, MaterialTheme.colorScheme.primary) else Modifier
    PixelImage(
      if (tool.selected) tool.selectedIcon else tool.icon,
      // the art stays sharp: one pixel of it covers as many screen pixels as the interface is
      // scaled
      LocalDensity.current.density.roundToInt().coerceAtLeast(1),
      ring
        .onFocusChanged { focused = it.isFocused }
        .semantics { contentDescription = tool.name }
        .selectable(selected = tool.selected, role = Role.RadioButton, onClick = tool.onChoose),
    )
  }
}
