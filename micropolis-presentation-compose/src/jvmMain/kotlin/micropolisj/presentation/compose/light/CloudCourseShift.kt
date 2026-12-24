package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Offset
import micropolisj.foundation.timing.WindDirection
import micropolisj.presentation.client.maplook.light.CloudCourse

/** How far the clouds have drifted, in tiles; reading it moves nothing. */
internal val CloudCourse.shift: Offset
  get() = Offset(shiftX, shiftY)

/**
 * The [shift] once the clouds have followed their clock to [millis] in [wind]. The window asks for
 * it while it draws; the same time asked again moves nothing.
 */
internal fun CloudCourse.followedTo(millis: Int, wind: WindDirection): Offset {
  follow(millis, wind)
  return shift
}
