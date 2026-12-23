package micropolisj.presentation.compose.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import micropolisj.presentation.compose.PixelImage
import micropolisj.presentation.compose.dialog.ScrollingForm
import micropolisj.presentation.compose.focus.LocalShowsFocusRing
import micropolisj.presentation.compose.focus.focusRingRoom
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

/** The room between two tool buttons, as the maintainer asked for. */
private val BUTTON_GAP = 4.dp

private val CARD_SHAPE = RoundedCornerShape(8.dp)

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
 * The tool palette, in the middle of its column: the [rows] of buttons of the classic palette as a
 * group of radio buttons, a little apart and the chosen one ringed in the accent, then a card with
 * the name of the chosen tool ([chosenName]) and its price ([cost]), which shows only while a tool
 * is chosen. In a low window or at a large interface size it scrolls.
 */
@Composable
public fun ToolPaletteContent(
  rows: List<List<ToolChoice>>,
  chosenName: String,
  cost: String,
  modifier: Modifier = Modifier,
) {
  ScrollingForm {
    Column(
      modifier.fillMaxWidth().padding(vertical = MicropolisTheme.spacing.m),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    ) {
      Column(
        Modifier.selectableGroup(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BUTTON_GAP),
      ) {
        rows.forEach { row ->
          Row(horizontalArrangement = Arrangement.spacedBy(BUTTON_GAP)) {
            row.forEach { ToolButton(it) }
          }
        }
      }
      if (chosenName.isNotEmpty()) {
        ChosenTool(chosenName, cost)
      }
    }
  }
}

@Composable
private fun ChosenTool(name: String, cost: String) {
  val scheme = MaterialTheme.colorScheme
  Column(
    Modifier.fillMaxWidth()
      .padding(horizontal = MicropolisTheme.spacing.s)
      .background(scheme.surfaceContainerLowest, CARD_SHAPE)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, CARD_SHAPE)
      .padding(MicropolisTheme.spacing.s)
      .semantics(mergeDescendants = true) {}
  ) {
    Text(name, fontWeight = FontWeight.SemiBold)
    if (cost.isNotEmpty()) {
      Text(cost, style = MicropolisTheme.type.caption.merge(MicropolisTheme.type.value))
    }
  }
}

/**
 * The rings of a tool button, both outside its picture, which stays as it is, so that no frame of a
 * picture hides them. The ring of the [focused] button keeps a gap of the ground to the picture;
 * that of the [chosen] one lies against it, as a thin line while both show, so that the three cases
 * differ by shape.
 */
@Composable
private fun Modifier.toolRings(chosen: Boolean, focused: Boolean): Modifier {
  val color = MaterialTheme.colorScheme.primary
  val width = MicropolisTheme.sizes.focusRing
  val room = focusRingRoom()
  return drawWithContent {
    drawContent()
    if (focused) {
      ringAround(color, room.toPx() - width.toPx(), width.toPx())
    }
    if (chosen) {
      ringAround(color, 0f, if (focused) width.toPx() / 2 else width.toPx())
    }
  }
}

/** A ring [width] thick whose inner edge lies [distance] outside what is drawn. */
private fun DrawScope.ringAround(color: Color, distance: Float, width: Float) {
  val middle = distance + width / 2
  drawRect(
    color,
    Offset(-middle, -middle),
    Size(size.width + 2 * middle, size.height + 2 * middle),
    style = Stroke(width),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolButton(tool: ToolChoice) {
  var focused by remember { mutableStateOf(false) }
  var size by remember { mutableStateOf(IntSize.Zero) }
  val view = remember { BringIntoViewRequester() }
  val scope = rememberCoroutineScope()
  val room = with(LocalDensity.current) { focusRingRoom().toPx() }
  HoverTip(tool.tip, TooltipAnchorPosition.Right) { tipFocus ->
    PixelImage(
      if (tool.selected) tool.selectedIcon else tool.icon,
      // the art stays sharp: one pixel of it covers as many screen pixels as the interface is
      // scaled
      LocalDensity.current.density.roundToInt().coerceAtLeast(1),
      tipFocus
        .toolRings(tool.selected, focused && LocalShowsFocusRing.current)
        .onSizeChanged { size = it }
        .bringIntoViewRequester(view)
        .onFocusChanged { state ->
          focused = state.hasFocus
          // the ring lies outside the button, so scrolling to the button alone would cut it off
          if (state.hasFocus) {
            scope.launch {
              view.bringIntoView(Rect(Offset.Zero, size.toSize()).inflate(room))
            }
          }
        }
        .semantics {
          contentDescription = tool.name
          stateDescription = tool.tip
        }
        .selectable(selected = tool.selected, role = Role.RadioButton, onClick = tool.onChoose),
    )
  }
}
