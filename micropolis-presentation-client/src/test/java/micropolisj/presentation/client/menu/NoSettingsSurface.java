package micropolisj.presentation.client.menu;

import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.SettingsSurface;

/** A surface that shows nothing of the settings. */
final class NoSettingsSurface implements SettingsSurface {

  @Override
  public int difficulty() {
    return 0;
  }

  @Override
  public int zoom() {
    return 0;
  }

  @Override
  public void showDifficulty(int level) {
    // nothing is shown
  }

  @Override
  public void showZoom(int size) {
    // nothing is shown
  }

  @Override
  public void showInterpolation(InterpolationMode mode) {
    // nothing is shown
  }

  @Override
  public void showReducedMotion(boolean reduced) {
    // nothing is shown
  }

  @Override
  public void showEffectsChosen() {
    // nothing is shown
  }

  @Override
  public void showLightChosen() {
    // nothing is shown
  }
}
