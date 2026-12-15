package micropolisj.subsystem.platform;

import com.formdev.flatlaf.FlatLaf;

/**
 * The themes of the controls around the map; the map keeps its own colors. All colors of a theme
 * are in the properties file next to its class.
 */
public enum InterfaceTheme {
  LIGHT,
  DARK,
  HIGH_CONTRAST;

  FlatLaf create() {
    return switch (this) {
      case LIGHT -> new MicropolisLightTheme();
      case DARK -> new MicropolisDarkTheme();
      case HIGH_CONTRAST -> new MicropolisContrastTheme();
    };
  }
}
