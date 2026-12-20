package micropolisj.presentation.client.maplook;

import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.GameMode;

/** Which pictures show a city, as its mode says. */
public final class ShownMode {
  private ShownMode() {}

  public static GraphicsSet graphicsOf(CityOptions options) {
    return options.mode() == GameMode.MODERN ? GraphicsSet.modern() : GraphicsSet.classic();
  }
}
