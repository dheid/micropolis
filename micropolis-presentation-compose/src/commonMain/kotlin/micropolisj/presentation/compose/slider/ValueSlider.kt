package micropolisj.presentation.compose.slider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.focus.focusRing

private val TRACK_HEIGHT = 4.dp
private val THUMB_SIZE = 18.dp
private val THUMB_BORDER = 2.dp
private val THUMB_SLOT = 44.dp

/**
 * A slider in whole units over [range], named [name] for screen readers, which read [valueText] as
 * its value; [steps] discrete positions between the ends (0: all values). It is drawn as a thin
 * track with a round thumb, without the dots of Material's steps, which looked like a dotted line.
 * A slider that is not [enabled] is drawn pale and cannot be moved. [onRelease] is called once the
 * player lets go of it, of the pointer or of an arrow key.
 */
@Composable
internal fun ValueSlider(
  name: String,
  value: Int,
  range: IntRange,
  valueText: String,
  steps: Int,
  onChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onRelease: () -> Unit = {},
) {
  val state =
    remember(range, steps) {
      SliderState(
        range.first.toFloat(),
        steps,
        trackRange = range.first.toFloat()..range.last.toFloat(),
      )
    }
  // the caller owns the value: the slider only reports where the player moved it
  SideEffect { state.value = value.toFloat() }
  val scheme = MaterialTheme.colorScheme
  val colors =
    SliderDefaults.colors(
      activeTrackColor = scheme.primary,
      inactiveTrackColor = scheme.outlineVariant,
      activeTickColor = Color.Transparent,
      inactiveTickColor = Color.Transparent,
    )
  val thumbBorder = if (enabled) scheme.primary else scheme.outlineVariant
  Slider(
    state = state,
    enabled = enabled,
    onValueChange = { onChange(it.roundToInt()) },
    onValueChangeFinished = onRelease,
    modifier =
      modifier.focusRing().semantics {
        contentDescription = name
        stateDescription = valueText
      },
    colors = colors,
    thumb = {
      // as tall as Material's thumb, so that the slider keeps its height and its focus ring
      Box(Modifier.size(THUMB_SIZE, THUMB_SLOT), contentAlignment = Alignment.Center) {
        Box(
          Modifier.size(THUMB_SIZE)
            .background(scheme.surfaceContainerLowest, CircleShape)
            .border(THUMB_BORDER, thumbBorder, CircleShape)
        )
      }
    },
    track = {
      SliderDefaults.Track(
        it,
        Modifier.height(TRACK_HEIGHT),
        enabled = enabled,
        colors = colors,
        drawStopIndicator = null,
        drawTick = { _, _ -> },
        thumbTrackGapSize = 0.dp,
      )
    },
  )
}
