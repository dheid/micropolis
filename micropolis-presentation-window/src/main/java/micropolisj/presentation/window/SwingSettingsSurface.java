package micropolisj.presentation.window;

import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.CitySettings;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.setting.SettingsSurface;
import micropolisj.presentation.compose.map.CityMapState;
import micropolisj.subsystem.platform.InterfaceLook;

/** Applies settings to the Swing front end: the map, the zoom and the look. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingSettingsSurface implements SettingsSurface {
  private final Supplier<CitySettings> choices;
  private final CityMapState map;
  private final MapZoom zoomControl;

  @Override
  public int difficulty() {
    return choices.get().getOptions().gameLevel();
  }

  @Override
  public int zoom() {
    return map.getView().getTileSize();
  }

  @Override
  public void showDifficulty(int level) {
    choices.get().setGameLevel(level);
  }

  @Override
  public void showZoom(int size) {
    zoomControl.zoomTo(size);
  }

  @Override
  public void showInterpolation(InterpolationMode mode) {
    map.setInterpolationMode(mode);
  }

  @Override
  public void showReducedMotion(boolean reduced) {
    map.setReducedMotion(reduced);
    InterfaceLook.reduceMotion(reduced);
  }

  @Override
  public void showTheme(InterfaceTheme theme) {
    InterfaceLook.apply(theme);
  }
}
