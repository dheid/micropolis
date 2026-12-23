package micropolisj.presentation.window;

import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.gameplay.CitySettings;
import micropolisj.presentation.client.map.MapZoom;
import micropolisj.presentation.client.setting.SettingsSurface;
import micropolisj.presentation.compose.map.CityMapState;

/** Applies settings to the front end: the map and its zoom. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SwingSettingsSurface implements SettingsSurface {
  private final Supplier<CitySettings> choices;
  private final CityMapState map;
  private final MapZoom zoomControl;
  private final Runnable lightChosen;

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
  }

  @Override
  public void showEffectsChosen() {
    map.getEffects().showEffectsChosen();
  }

  @Override
  public void showLightChosen() {
    lightChosen.run();
  }
}
