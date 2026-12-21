package micropolisj.presentation.client.maplook.motion;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.presentation.client.maplook.SpriteGlide;

/**
 * The way one sprite went, cut into steps of equal length: where the last trace was left, so that
 * the next one follows at a fixed distance however often the sprite is looked at. Nothing is
 * allocated while the game runs.
 */
final class TrailRoute {
  private float lastX;
  private float lastY;
  private boolean hasLast;
  private boolean isFollowed;

  /** The direction of the last way as a vector of length 1, 0 where there was none. */
  @Getter(AccessLevel.PACKAGE)
  private float headingX;

  @Getter(AccessLevel.PACKAGE)
  private float headingY;

  /**
   * Leaves a trace at every {@code step} units between the last trace and {@code toX, toY}. A
   * sprite that is new, or that jumped farther than a glide, starts anew at its position and leaves
   * none. The first trace of a new sprite starts at {@code fromX, fromY}, where it was before.
   */
  void follow(float fromX, float fromY, float toX, float toY, float step, TrailStep sink) {
    isFollowed = true;
    if (!hasLast) {
      lastX = fromX;
      lastY = fromY;
      hasLast = true;
    }
    float distance = (float) Math.hypot(toX - lastX, toY - lastY);
    if (distance > SpriteGlide.JUMP_UNITS) {
      lastX = toX;
      lastY = toY;
      return;
    }
    headingX = distance == 0 ? 0 : (toX - lastX) / distance;
    headingY = distance == 0 ? 0 : (toY - lastY) / distance;
    int steps = (int) (distance / step);
    for (int i = 0; i < steps; i++) {
      lastX += headingX * step;
      lastY += headingY * step;
      sink.leaveAt(lastX, lastY);
    }
  }

  /** Forgets the way if the sprite was not followed since the last call, because it is gone. */
  void endRound() {
    if (!isFollowed) {
      hasLast = false;
    }
    isFollowed = false;
  }
}
