package micropolisj.presentation.compose.window

import micropolisj.presentation.client.setting.ScreenArea

/** Where the window of the game is on the screen and how large it is. */
public interface WindowArea {
  /** Places the window at [area] on the screen, in dp. */
  public fun placeAt(area: ScreenArea)

  /** Makes the window fill the screen, as its maximize button does. */
  public fun maximize()

  /** Where the window is on the screen and how large it is, in dp. */
  public fun bounds(): ScreenArea

  /** Whether the window fills the screen. */
  public fun isMaximized(): Boolean
}
