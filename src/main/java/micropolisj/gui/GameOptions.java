package micropolisj.gui;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.With;
import micropolisj.engine.GameLevel;

/**
 * The options a player can edit in the settings dialog. Out-of-range values are normalized because
 * they may come from a hand-edited preferences file. An empty language follows the system.
 */
record GameOptions(
    @With(AccessLevel.PACKAGE) boolean sound,
    int difficulty,
    String language,
    int zoom,
    @With(AccessLevel.PACKAGE) InterpolationMode interpolation,
    boolean reducedMotion,
    int uiScale,
    boolean autosave) {

  private static final int DEFAULT_ZOOM = 16;

  GameOptions {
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

  GameOptions withDifficultyAndZoom(int newDifficulty, int newZoom) {
    return new GameOptions(
        sound, newDifficulty, language, newZoom, interpolation, reducedMotion, uiScale, autosave);
  }
}
