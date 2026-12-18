package micropolisj.presentation.compose

import micropolisj.foundation.setting.InterfaceTheme

/** A Compose panel that draws in the colors of a theme at an interface size. */
public interface Appearance {
  /** Draws in the colors of [theme] and at the interface size [zoom]. */
  public fun setAppearance(theme: InterfaceTheme, zoom: Float)

  public companion object {
    /** Gives every one of [panels] the same [theme] and [zoom]. */
    @JvmStatic
    public fun apply(theme: InterfaceTheme, zoom: Float, vararg panels: Appearance) {
      panels.forEach { it.setAppearance(theme, zoom) }
    }
  }
}
