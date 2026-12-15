package micropolisj.subsystem.platform;

import com.formdev.flatlaf.FlatLaf;
import micropolisj.foundation.setting.InterfaceTheme;

/** Maps each {@link InterfaceTheme} to its FlatLaf look; all colors are in the properties files. */
final class ThemeLooks {
  private ThemeLooks() {}

  static FlatLaf create(InterfaceTheme theme) {
    return switch (theme) {
      case LIGHT -> new MicropolisLightTheme();
      case DARK -> new MicropolisDarkTheme();
      case HIGH_CONTRAST -> new MicropolisContrastTheme();
    };
  }
}
