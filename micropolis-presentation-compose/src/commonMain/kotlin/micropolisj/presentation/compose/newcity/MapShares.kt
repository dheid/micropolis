package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The shares of a map in whole percent, which add up to 100. */
public data class MapShares(val water: Int, val forest: Int, val land: Int)

// the colors of river, woods and bare ground of the classic map; water and forest differ in
// lightness, so that they stay apart in grayscale
private val WATER_COLOR = Color(0xFF2F6FB5)
private val FOREST_COLOR = Color(0xFF2E7D32)
private val LAND_COLOR = Color(0xFFC9BFA0)

private val BAR_HEIGHT = 10.dp
private val SWATCH_SIZE = 12.dp
private val SWATCH_SHAPE = RoundedCornerShape(3.dp)

private data class Share(val label: String, val percent: Int, val color: Color)

/**
 * The stacked bar of the [shares] and the legend that names each with its number. The bar is only
 * decoration; the legend is one node for screen readers, which reads out changed values.
 */
@Composable
internal fun MapSharesLegend(shares: MapShares, texts: NewCityTexts) {
  val entries =
    listOf(
      Share(texts.water, shares.water, WATER_COLOR),
      Share(texts.forest, shares.forest, FOREST_COLOR),
      Share(texts.land, shares.land, LAND_COLOR),
    )
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
  ) {
    SharesBar(entries)
    FlowRow(
      Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
        liveRegion = LiveRegionMode.Polite
      },
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    ) {
      entries.forEach { LegendEntry(it, texts.percent(it.percent)) }
    }
  }
}

@Composable
private fun SharesBar(entries: List<Share>) {
  Row(
    Modifier.fillMaxWidth()
      .height(BAR_HEIGHT)
      .clip(CircleShape)
      .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outline, CircleShape)
  ) {
    // a weight must be positive, so a share of nothing has no segment
    entries
      .filter { it.percent > 0 }
      .forEach {
        Box(Modifier.weight(it.percent.toFloat()).fillMaxHeight().background(it.color))
      }
  }
}

@Composable
private fun LegendEntry(share: Share, percent: String) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      Modifier.size(SWATCH_SIZE)
        .background(share.color, SWATCH_SHAPE)
        .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outline, SWATCH_SHAPE)
    )
    Text(
      buildAnnotatedString {
        append("${share.label} ")
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(percent) }
      },
      style = MicropolisTheme.type.caption,
    )
  }
}
