package micropolisj.subsystem.platform;

import com.formdev.flatlaf.FlatLaf;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import micropolisj.foundation.setting.InterfaceColors;
import micropolisj.foundation.setting.InterfaceTheme;

/**
 * Maps each {@link InterfaceTheme} to its FlatLaf look; the colors come from {@link
 * InterfaceColors}, only what FlatLaf alone needs is in the properties files.
 */
final class ThemeLooks {
  private ThemeLooks() {}

  /** The colors of the theme in the form FlatLaf reads them: {@code #rrggbb}. */
  static Map<String, String> colors(InterfaceTheme theme) {
    Map<String, String> hex = new LinkedHashMap<>();
    InterfaceColors.forTheme(theme)
        .forEach((key, rgb) -> hex.put(key, "#" + HexFormat.of().toHexDigits(rgb).substring(2)));
    return hex;
  }

  static FlatLaf create(InterfaceTheme theme) {
    FlatLaf look =
        switch (theme) {
          case LIGHT -> new MicropolisLightTheme();
          case DARK -> new MicropolisDarkTheme();
          case HIGH_CONTRAST -> new MicropolisContrastTheme();
        };
    look.setExtraDefaults(colors(theme));
    return look;
  }
}
