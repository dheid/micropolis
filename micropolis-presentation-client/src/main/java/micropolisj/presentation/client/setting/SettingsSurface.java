package micropolisj.presentation.client.setting;

import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;

/** What a front end shows of the settings and how it takes over a change. */
public interface SettingsSurface {

  /** The difficulty of the city in play. */
  int difficulty();

  /** The tile size the map is drawn at. */
  int zoom();

  void showDifficulty(int level);

  void showZoom(int size);

  void showInterpolation(InterpolationMode mode);

  void showReducedMotion(boolean reduced);

  void showTheme(InterfaceTheme theme);
}
