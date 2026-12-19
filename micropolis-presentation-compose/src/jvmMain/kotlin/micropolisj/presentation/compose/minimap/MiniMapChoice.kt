package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.jvm.optionals.getOrNull
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapLegend
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.choice.invertedChoiceGap
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The two groups of maps: what is built, and the overlays of what the simulation measures. */
internal enum class MapGroup(val key: String, val states: List<MapState>) {
  ZONES(
    "menu.zones",
    listOf(
      MapState.ALL,
      MapState.RESIDENTIAL,
      MapState.COMMERCIAL,
      MapState.INDUSTRIAL,
      MapState.TRANSPORT,
    ),
  ),
  OVERLAYS(
    "menu.overlays",
    listOf(
      MapState.POPDEN_OVERLAY,
      MapState.GROWTHRATE_OVERLAY,
      MapState.LANDVALUE_OVERLAY,
      MapState.CRIME_OVERLAY,
      MapState.POLICE_OVERLAY,
      MapState.FIRE_OVERLAY,
      MapState.POLLUTE_OVERLAY,
      MapState.TRAFFIC_OVERLAY,
      MapState.POWER_OVERLAY,
      MapState.FILTER_OVERLAY,
    ),
  );

  companion object {
    fun of(state: MapState): MapGroup = if (state in ZONES.states) ZONES else OVERLAYS
  }
}

// the track of the segmented control is a shade of the card, the chosen segment the card itself
private const val TRACK_SHADE = 0.07f
private const val CHIP_FILL = 0.14f

private val TRACK_SHAPE = RoundedCornerShape(6.dp)
private val SEGMENT_SHAPE = RoundedCornerShape(4.dp)
private val CHIP_SHAPE = RoundedCornerShape(16.dp)
private val TRACK_PADDING = 2.dp
// the swatches of the legend, as in the mockups
private val SWATCH_WIDTH = 22.dp
private val SWATCH_HEIGHT = 10.dp
private val SWATCH_GAP = 2.dp
private val SWATCH_SHAPE = RoundedCornerShape(2.dp)

/**
 * Zones or overlays as a segmented control: a segment switches to the first map of its group, so
 * that the choice is one click away from the other group.
 */
@Composable
private fun MapGroups(chosen: MapState, choose: (MapState) -> Unit) {
  val scheme = MaterialTheme.colorScheme
  val card = scheme.surfaceContainerLowest
  val shown = MapGroup.of(chosen)
  Row(
    Modifier.background(scheme.onSurface.copy(alpha = TRACK_SHADE).compositeOver(card), TRACK_SHAPE)
      .padding(TRACK_PADDING)
  ) {
    for (group in MapGroup.entries) {
      val selected = group == shown
      Text(
        guiText(group.key),
        Modifier.clip(SEGMENT_SHAPE)
          .background(
            if (selected) scheme.secondaryContainer else scheme.secondaryContainer.copy(alpha = 0f)
          )
          .focusRing()
          .invertedChoiceGap(selected, SEGMENT_SHAPE)
          .selectable(selected, role = Role.Tab) {
            if (!selected) {
              choose(group.states.first())
            }
          }
          .heightIn(min = MicropolisTheme.sizes.target)
          .padding(horizontal = MicropolisTheme.spacing.s),
        color = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
      )
    }
  }
}

/** The map shown, as a chip that opens the maps of its group, and the legend of its colors. */
@Composable
internal fun MapChoice(chosen: MapState, choose: (MapState) -> Unit) {
  val group = MapGroup.of(chosen)
  var open by remember { mutableStateOf(false) }
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(Modifier.weight(1f, fill = false)) {
      Chip(guiText("${group.key}.$chosen")) { open = true }
      DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        for (state in group.states) {
          ChoiceItem(guiText("${group.key}.$state"), state == chosen) {
            choose(state)
            open = false
          }
        }
      }
    }
    Legend(chosen)
  }
}

@Composable
private fun Chip(name: String, onClick: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  val fill = scheme.primary.copy(alpha = CHIP_FILL).compositeOver(scheme.surfaceContainerLowest)
  Row(
    Modifier.testTag("minimap.choice")
      .clip(CHIP_SHAPE)
      .background(fill)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, CHIP_SHAPE)
      .focusRing()
      .clickable(role = Role.DropdownList, onClick = onClick)
      .heightIn(min = MicropolisTheme.sizes.control)
      .padding(horizontal = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, color = scheme.onSurface)
    Text("▾", color = scheme.onSurfaceVariant)
  }
}

@Composable
private fun ChoiceItem(name: String, selected: Boolean, onClick: () -> Unit) {
  DropdownMenuItem(
    text = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null)
        Text(name, Modifier.padding(start = MicropolisTheme.spacing.xs))
      }
    },
    onClick = onClick,
    modifier =
      Modifier.semantics {
        role = Role.RadioButton
        this.selected = selected
      },
  )
}

/**
 * The legend of the maps of values: the words for both ends with the colors of the levels between
 * them; the description names the colors for who cannot see them.
 */
@Composable
private fun Legend(state: MapState) {
  val legend = MiniMapLegend.forMap(state).getOrNull() ?: return
  val description =
    guiText(if (state == MapState.GROWTHRATE_OVERLAY) "legend_text.change" else "legend_text.level")
  val scheme = MaterialTheme.colorScheme
  Row(
    Modifier.testTag("minimap.legend").semantics(mergeDescendants = true) {
      contentDescription = description
    },
    horizontalArrangement = Arrangement.spacedBy(SWATCH_GAP),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LegendWord(guiText(legend.startKey()))
    Spacer(Modifier.width(SWATCH_GAP))
    for (color in legend.colors()) {
      Box(
        Modifier.size(SWATCH_WIDTH, SWATCH_HEIGHT)
          .background(Color(color), SWATCH_SHAPE)
          .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, SWATCH_SHAPE)
      )
    }
    Spacer(Modifier.width(SWATCH_GAP))
    LegendWord(guiText(legend.endKey()))
  }
}

@Composable
private fun LegendWord(text: String) {
  Text(
    text,
    style = MicropolisTheme.type.caption,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    maxLines = 1,
  )
}

/** The segmented control of [model] for zones or overlays, for the header of the mini map. */
@Composable
public fun MiniMapGroups(model: MiniMapModel) {
  val state by
    rememberModelState(
      model,
      read = { it.state },
      attach = { source, changed ->
        val stop = source.subscribe { changed() }
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  MapGroups(state, model::select)
}
