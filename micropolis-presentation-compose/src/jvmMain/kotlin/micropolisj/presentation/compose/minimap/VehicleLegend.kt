package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.minimap.VehicleMarker
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

private val SYMBOL = 22.dp

// the size of the outlines, which are drawn in pixels around their middle
private const val DRAWN_SIZE = 22f

/** Names the marks of the vehicles and moving disasters on the small map. */
@Composable
internal fun VehicleLegend() {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    VehicleMarker.KINDS.forEach { kind ->
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
      ) {
        Canvas(Modifier.size(SYMBOL)) {
          drawVehicle(kind, center.x, center.y, size.width / DRAWN_SIZE)
        }
        Text(guiText("minimap.vehicle.${kind.name}"), style = MicropolisTheme.type.label)
      }
    }
  }
}
