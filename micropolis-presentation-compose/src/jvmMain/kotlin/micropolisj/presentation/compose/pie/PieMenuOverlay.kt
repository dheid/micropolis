package micropolisj.presentation.compose.pie

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.gameplay.setting.Tuning
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.pie.PieBox
import micropolisj.presentation.client.pie.PieKind
import micropolisj.presentation.client.pie.PieLayout
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.pie.PieView
import micropolisj.presentation.client.tool.ToolPrice
import micropolisj.presentation.compose.PixelImage
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadIcon
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val HIGHLIGHT = 0.18f
private val ENTRY_SHAPE = RoundedCornerShape(4.dp)
private val PLATE_SHAPE = RoundedCornerShape(8.dp)

/**
 * The open pie menu of [menu] over the map, once it is to be drawn: the name of the highlighted
 * entry on a plate above, the entries around the middle. It takes no pointer input, which goes on
 * to the map. [pixelScale] is the pixels of the screen per pixel of the map, [tuning] holds the
 * prices.
 */
@Composable
internal fun PieMenuOverlay(
  menu: PieMenu,
  open: PieView?,
  pixelScale: Float,
  graphics: GraphicsSet,
  tuning: Tuning,
) {
  if (open == null || !open.visible()) {
    return
  }
  val middle = IntOffset((open.x() * pixelScale).roundToInt(), (open.y() * pixelScale).roundToInt())
  val boxes = remember(open.kind(), open.slots()) { PieLayout.boxes(open.kind(), open.slots()) }
  val density = LocalDensity.current
  val top = with(density) { (boxes.minOf { it.y() } - PieLayout.PLATE_ROOM).dp.roundToPx() }
  Box {
    boxes.forEach { box ->
      val offset =
        with(density) { IntOffset(box.x().dp.roundToPx(), box.y().dp.roundToPx()) } + middle
      PieEntry(menu, open, box, graphics, Modifier.offset { offset })
    }
    PiePlate(open, tuning, Modifier.centeredAt(middle + IntOffset(0, top)))
  }
}

// places the node with the middle of its upper edge at [spot], whatever its width is
private fun Modifier.centeredAt(spot: IntOffset): Modifier = layout { measurable, constraints ->
  val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
  layout(placeable.width, placeable.height) {
    placeable.place(spot.x - placeable.width / 2, spot.y)
  }
}

@Composable
private fun PieEntry(
  menu: PieMenu,
  open: PieView,
  box: PieBox,
  graphics: GraphicsSet,
  modifier: Modifier,
) {
  val slot = open.slots()[box.index()]
  val active = open.active() == box.index()
  val name = entryName(open, box.index())
  val scheme = MaterialTheme.colorScheme
  val fill = if (active) scheme.primary.copy(alpha = HIGHLIGHT) else scheme.surfaceContainerLowest
  Box(
    modifier
      .size(box.width().dp, box.height().dp)
      .background(scheme.surfaceContainerLowest, ENTRY_SHAPE)
      .background(fill, ENTRY_SHAPE)
      .border(
        if (active) 3.dp else 1.dp,
        if (active) scheme.primary else scheme.onSurfaceVariant,
        ENTRY_SHAPE,
      )
      .semantics {
        contentDescription = name
        selected = active
        onClick {
          menu.choose(box.index(), open.x(), open.y())
          true
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    val tool = slot.tool()
    if (tool == null) {
      Text("$name ▸", fontWeight = FontWeight.SemiBold, softWrap = false)
    } else {
      PixelImage(
        entryIcon(graphics, guiText("tool.${tool.name}.selected_icon")),
        LocalDensity.current.density.roundToInt().coerceAtLeast(1),
      )
    }
  }
}

@Composable
private fun entryIcon(graphics: GraphicsSet, resource: String): ImageBitmap =
  remember(graphics, resource) { loadIcon(graphics, resource) }

@Composable
private fun entryName(open: PieView, index: Int): String {
  val slot = open.slots()[index]
  val tool = slot.tool()
  return when {
    tool != null -> guiText("tool.${tool.name}.name")
    slot.submenu() == PieKind.ZONE -> guiText("pie.zone")
    else -> guiText("pie.build")
  }
}

@Composable
private fun PiePlate(open: PieView, tuning: Tuning, modifier: Modifier) {
  val tool = open.slots().getOrNull(open.active())?.tool()
  val name =
    when {
      open.active() >= 0 -> entryName(open, open.active())
      open.kind() == PieKind.ZONE -> guiText("pie.zone")
      open.kind() == PieKind.BUILD -> guiText("pie.build")
      else -> guiText("pie.title")
    }
  val scheme = MaterialTheme.colorScheme
  Row(
    modifier
      .background(scheme.surfaceContainerLowest, PLATE_SHAPE)
      .border(1.dp, scheme.onSurfaceVariant, PLATE_SHAPE)
      .padding(horizontal = 12.dp, vertical = MicropolisTheme.spacing.xs)
      .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(name, fontWeight = FontWeight.SemiBold, softWrap = false)
    val cost = ToolPrice.textOf(tool, tuning)
    if (cost.isNotEmpty()) {
      Text(cost, style = MicropolisTheme.type.value, softWrap = false)
    }
  }
}
