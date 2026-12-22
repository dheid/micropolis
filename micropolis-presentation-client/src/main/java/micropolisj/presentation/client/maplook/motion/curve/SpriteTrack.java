package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.maplook.SpriteAltitude;

/** The recent course of one sprite. It must not hold on to the sprite. */
final class SpriteTrack {
  private final SlidingMean x;
  private final SlidingMean y;
  private final SlidingMean heading;
  private final SlidingMean altitude;

  /** The course of {@code sprite}, which so far stood at {@code startX}, {@code startY}. */
  SpriteTrack(SpriteView sprite, int startX, int startY) {
    SpriteKind kind = sprite.getKind();
    int window = SmoothingWindows.windowOf(kind);
    x = new SlidingMean(window, startX);
    y = new SlidingMean(window, startY);
    heading = new SlidingMean(window, SpriteHeadings.degreesOf(kind, sprite.getFrame()));
    altitude = new SlidingMean(window, SpriteAltitude.altitudeOf(kind, sprite.getFrame()));
  }

  /** Where the course ends, in sprite units. */
  int getEndX() {
    return x.getNewest();
  }

  int getEndY() {
    return y.getNewest();
  }

  void add(SpriteView sprite) {
    SpriteKind kind = sprite.getKind();
    int frame = sprite.getFrame();
    x.add(sprite.getX());
    y.add(sprite.getY());
    heading.add(
        SpriteHeadings.unwrapped(heading.getNewest(), SpriteHeadings.degreesOf(kind, frame)));
    altitude.add(SpriteAltitude.altitudeOf(kind, frame));
  }

  SpritePose poseOf(SpriteView sprite, int permille) {
    SpriteKind kind = sprite.getKind();
    int frame = sprite.getFrame();
    float turn = 0;
    if (SpriteHeadings.isTurning(kind) && !SpriteHeadings.isTakeOff(kind, frame)) {
      float degrees = heading.meanAt(permille);
      frame = SpriteHeadings.frameOf(degrees);
      turn = SpriteHeadings.turnOf(degrees);
    }
    return new SpritePose(
        x.meanAt(permille), y.meanAt(permille), frame, turn, altitude.meanAt(permille));
  }
}
