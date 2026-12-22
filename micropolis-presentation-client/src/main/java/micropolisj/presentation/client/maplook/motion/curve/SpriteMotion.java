package micropolisj.presentation.client.maplook.motion.curve;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.MapMaker;
import java.util.Map;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.maplook.SpriteGlide;
import org.jspecify.annotations.Nullable;

/**
 * The history of the recent steps of each sprite, from which the modern mode draws them on smooth
 * curves: they turn gradually instead of in steps of 45 degrees and climb gradually. The course is
 * the mean of the last steps (see {@link SmoothingWindows}), so the picture follows a little behind
 * the sprite and reaches it once it stands. The sprites are only read, so the simulation is the
 * same with or without (AGENTS.md 6.1).
 */
public final class SpriteMotion implements SpritePoses {
  private static final int FULL_STEP_PERMILLE = 1000;

  /** Weak keys, compared by identity: a discarded sprite takes its history with it. */
  private final Map<SpriteView, SpriteTrack> tracks = new MapMaker().weakKeys().makeMap();

  /** Records the step that {@code sprite} has just made; to call after each move. */
  public void moved(SpriteView sprite) {
    if (!sprite.isVisible()
        || SmoothingWindows.windowOf(sprite.getKind()) == SmoothingWindows.NONE) {
      tracks.remove(sprite);
      return;
    }
    SpriteTrack track = tracks.get(sprite);
    if (track == null) {
      track = start(sprite, sprite.getLastX(), sprite.getLastY());
    } else if (isJump(track.getEndX(), track.getEndY(), sprite)) {
      track = start(sprite, sprite.getX(), sprite.getY());
    }
    track.add(sprite);
  }

  /** A sprite without history glides straight between its last and its current position. */
  @Override
  public SpritePose poseOf(SpriteView sprite, int glidePermille) {
    checkArgument(
        glidePermille >= 0 && glidePermille <= FULL_STEP_PERMILLE,
        "glidePermille must be between 0 and %s, but was %s",
        FULL_STEP_PERMILLE,
        glidePermille);
    @Nullable SpriteTrack track = tracks.get(sprite);
    if (track != null && sprite.isVisible()) {
      return track.poseOf(sprite, glidePermille);
    }
    return SpritePoses.straight(sprite, glidePermille);
  }

  private SpriteTrack start(SpriteView sprite, int fromX, int fromY) {
    boolean isPlacedAnew = isJump(fromX, fromY, sprite);
    SpriteTrack track =
        new SpriteTrack(
            sprite, isPlacedAnew ? sprite.getX() : fromX, isPlacedAnew ? sprite.getY() : fromY);
    tracks.put(sprite, track);
    return track;
  }

  private static boolean isJump(int fromX, int fromY, SpriteView sprite) {
    return Math.abs(sprite.getX() - fromX) > SpriteGlide.JUMP_UNITS
        || Math.abs(sprite.getY() - fromY) > SpriteGlide.JUMP_UNITS;
  }
}
