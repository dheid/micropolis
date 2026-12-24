package micropolisj.presentation.compose.forecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.forecast.FailedPreview
import micropolisj.presentation.client.forecast.FinishedPreview
import micropolisj.presentation.client.forecast.NoPreview
import micropolisj.presentation.client.forecast.Placement
import micropolisj.presentation.client.forecast.PreviewMode
import micropolisj.presentation.client.forecast.PreviewState
import micropolisj.presentation.client.forecast.RunningPreview
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.card.BesidePlace
import micropolisj.presentation.compose.card.cardPicture
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.loadIcon
import micropolisj.presentation.compose.map.ViewSnapshot
import micropolisj.presentation.compose.rememberModelState

/**
 * The card of the building that [previews] holds, on the map beside its ground, which keeps an
 * outline in the accent; the card follows the map in [view], tiles [pixelScale] screen pixels per
 * pixel of the map. The keys go to the card when it opens and back to the map, by [toMap], when it
 * closes while it has them. The picture of the tool is drawn as the [graphics] have it.
 */
@Composable
internal fun ForecastOverlay(
  previews: PreviewMode,
  view: State<ViewSnapshot>,
  pixelScale: Float,
  graphics: GraphicsSet,
  reducedMotion: Boolean,
  toMap: () -> Unit,
) {
  val preview by
    rememberModelState(
      previews,
      read = { it.state },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val placement = placementOf(preview)
  var hasKeys by remember { mutableStateOf(false) }
  LaunchedEffect(placement == null) {
    if (placement == null && hasKeys) {
      hasKeys = false
      toMap()
    }
  }
  if (placement == null) return
  val buildFocus = remember { FocusRequester() }
  LaunchedEffect(placement) { buildFocus.requestFocus() }
  val part = view.value
  val tile = part.tileSize * pixelScale
  val area = placement.area()
  val corner =
    Offset(
      (area.x * part.tileSize - part.originX) * pixelScale,
      (area.y * part.tileSize - part.originY) * pixelScale,
    )
  BesidePlace(Rect(corner, Size(area.width * tile, area.height * tile))) { beside ->
    val key = "tool.${placement.tool().name}"
    ForecastCard(
      guiText("$key.name"),
      preview,
      previews::buildHere,
      previews::dismiss,
      // a card that is taken away loses the keys too, which must not count
      beside.onFocusChanged { if (previews.state !is NoPreview) hasKeys = it.hasFocus },
      buildFocus,
      reducedMotion,
    ) {
      val resource = guiText("$key.flat_icon")
      val icon = remember(graphics, resource) { loadIcon(graphics, resource) }
      Image(
        icon,
        contentDescription = null,
        Modifier.cardPicture().padding(2.dp).testTag("preview.picture"),
        filterQuality = FilterQuality.High,
      )
    }
  }
}

private fun placementOf(preview: PreviewState): Placement? =
  when (preview) {
    is RunningPreview -> preview.placement()
    is FinishedPreview -> preview.placement()
    is FailedPreview -> preview.placement()
    is NoPreview -> null
  }
