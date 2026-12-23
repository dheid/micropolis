package micropolisj.presentation.client.setting;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterpolationMode;

/** A settings surface that writes down what it was told, with a difficulty and zoom to report. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class RecordingSettingsSurface implements SettingsSurface {
  @Getter(AccessLevel.PACKAGE)
  private final List<String> calls = new ArrayList<>();

  private final int reportedDifficulty;
  private final int reportedZoom;

  @Override
  public int difficulty() {
    return reportedDifficulty;
  }

  @Override
  public int zoom() {
    return reportedZoom;
  }

  @Override
  public void showDifficulty(int level) {
    calls.add("difficulty " + level);
  }

  @Override
  public void showZoom(int size) {
    calls.add("zoom " + size);
  }

  @Override
  public void showInterpolation(InterpolationMode mode) {
    calls.add("interpolation " + mode);
  }

  @Override
  public void showReducedMotion(boolean reduced) {
    calls.add("motion " + reduced);
  }

  @Override
  public void showEffectsChosen() {
    calls.add("effects chosen");
  }

  @Override
  public void showLightChosen() {
    calls.add("light chosen");
  }
}
