package micropolisj.gui.setting;

import java.util.Objects;
import lombok.With;
import micropolisj.engine.setting.GameLevel;
import micropolisj.gui.platform.UiScale;
import micropolisj.gui.render.InterpolationMode;
import micropolisj.gui.render.ZoomLevels;

/**
 * The options a player can edit in the settings dialog. Out-of-range values are normalized because
 * they may come from a hand-edited preferences file. An empty language follows the system.
 */
public record GameOptions(
    @With boolean sound,
    int difficulty,
    String language,
    int zoom,
    @With InterpolationMode interpolation,
    boolean reducedMotion,
    int uiScale,
    boolean autosave) {

  private static final int DEFAULT_ZOOM = 16;

  public GameOptions {
    Objects.requireNonNull(language, "language");
    Objects.requireNonNull(interpolation, "interpolation");
    difficulty = Math.clamp(difficulty, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    zoom = ZoomLevels.nearest(zoom);
    uiScale = UiScale.nearest(uiScale);
  }

  static GameOptions defaults() {
    return new GameOptions(
        true,
        GameLevel.MIN_LEVEL,
        "",
        DEFAULT_ZOOM,
        InterpolationMode.BILINEAR,
        false,
        UiScale.AUTOMATIC,
        true);
  }

  public GameOptions withDifficultyAndZoom(int newDifficulty, int newZoom) {
    return new GameOptions(
        sound, newDifficulty, language, newZoom, interpolation, reducedMotion, uiScale, autosave);
  }
}
