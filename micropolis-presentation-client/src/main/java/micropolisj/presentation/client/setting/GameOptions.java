package micropolisj.presentation.client.setting;

import static com.google.common.base.Preconditions.checkNotNull;

import lombok.With;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.foundation.setting.UiScale;
import micropolisj.foundation.setting.ZoomLevels;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.GameLevel;

/**
 * The options a player can edit in the settings dialog. Out-of-range values are normalized because
 * they may come from a hand-edited preferences file. An empty language follows the system.
 */
public record GameOptions(
    @With boolean sound,
    @With int difficulty,
    @With String language,
    @With int zoom,
    @With InterpolationMode interpolation,
    @With boolean reducedMotion,
    @With int uiScale,
    @With boolean autosave,
    @With boolean pauseInBackground,
    @With InterfaceTheme theme,
    @With WheelMode wheel,
    @With boolean resumeLastCity,
    @With boolean praise,
    @With boolean explanations,
    @With boolean undo,
    @With boolean announceScenario,
    @With boolean pieMenu) {

  private static final int DEFAULT_ZOOM = 16;

  public GameOptions {
    checkNotNull(language, "language");
    checkNotNull(interpolation, "interpolation");
    checkNotNull(theme, "theme");
    checkNotNull(wheel, "wheel");
    difficulty = Math.clamp(difficulty, GameLevel.MIN_LEVEL, GameLevel.MAX_LEVEL);
    zoom = ZoomLevels.nearest(zoom);
    uiScale = UiScale.nearest(uiScale);
  }

  public static GameOptions defaults() {
    return new GameOptions(
        /* sound= */ true,
        GameLevel.MIN_LEVEL,
        "",
        DEFAULT_ZOOM,
        InterpolationMode.BILINEAR,
        /* reducedMotion= */ false,
        UiScale.AUTOMATIC,
        /* autosave= */ true,
        /* pauseInBackground= */ true,
        InterfaceTheme.LIGHT,
        WheelMode.AUTOMATIC,
        /* resumeLastCity= */ false,
        /* praise= */ true,
        /* explanations= */ true,
        /* undo= */ false,
        /* announceScenario= */ false,
        /* pieMenu= */ true);
  }

  public GameOptions withDifficultyAndZoom(int newDifficulty, int newZoom) {
    return new GameOptions(
        sound,
        newDifficulty,
        language,
        newZoom,
        interpolation,
        reducedMotion,
        uiScale,
        autosave,
        pauseInBackground,
        theme,
        wheel,
        resumeLastCity,
        praise,
        explanations,
        undo,
        announceScenario,
        pieMenu);
  }

  /**
   * Whether the player wants to see the message, as praise and explanations can be switched off.
   */
  public boolean shows(MicropolisMessage message) {
    return (praise || !message.isPraise()) && (explanations || !message.isExplanation());
  }
}
