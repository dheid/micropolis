package micropolisj.presentation.compose.window

import java.awt.GraphicsConfiguration
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import micropolisj.presentation.client.setting.ScreenArea

private const val PERCENT = 100

/**
 * The usable area of every screen, without the taskbar or the Dock, in the units of the window
 * positions; none without a display. Compose has no list of the screens, so AWT gives it.
 */
public fun usableScreens(): List<ScreenArea> {
  if (GraphicsEnvironment.isHeadless()) {
    return emptyList()
  }
  return GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.map {
    usableArea(it.defaultConfiguration)
  }
}

internal fun usableArea(config: GraphicsConfiguration): ScreenArea {
  val bounds = config.bounds
  val insets = Toolkit.getDefaultToolkit().getScreenInsets(config)
  return ScreenArea(
    bounds.x + insets.left,
    bounds.y + insets.top,
    bounds.width - insets.left - insets.right,
    bounds.height - insets.top - insets.bottom,
  )
}

/**
 * The usable size and the scale of every screen, for a problem report; "none" without a display.
 */
internal fun describeScreens(): String {
  if (GraphicsEnvironment.isHeadless()) {
    return "none"
  }
  return GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.joinToString(" and ") {
    val config = it.defaultConfiguration
    val area = usableArea(config)
    "${area.width()} x ${area.height()} at ${(config.defaultTransform.scaleX * PERCENT).toInt()} %"
  }
}
