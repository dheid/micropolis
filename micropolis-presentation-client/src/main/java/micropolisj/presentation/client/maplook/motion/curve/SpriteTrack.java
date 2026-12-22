package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.maplook.SpriteAltitude;

/** The recent course of one sprite. It must not hold on to the sprite. */
final class SpriteTrack {
  private static final int HALVES = 2;

  private final SlidingMean x;
  private final SlidingMean y;
  private final SteadyCourse course;

  /** In half degrees, because the middle of two headings is no whole degree. */
  private final SlidingMean heading;

  private final SlidingMean altitude;

  /** The course of {@code sprite}, which so far stood at {@code startX}, {@code startY}. */
  SpriteTrack(SpriteView sprite, int startX, int startY) {
    SpriteKind kind = sprite.getKind();
    int window = SmoothingWindows.windowOf(kind);
    x = new SlidingMean(window, startX);
    y = new SlidingMean(window, startY);
    int degrees = SpriteHeadings.degreesOf(kind, sprite.getFrame());
    course = new SteadyCourse(SmoothingWindows.longestSwingOf(kind), HALVES * degrees);
    heading = new SlidingMean(window, HALVES * degrees);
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
    course.add(
        HALVES
            * SpriteHeadings.unwrapped(
                course.getHeading() / HALVES, SpriteHeadings.degreesOf(kind, frame)));
    heading.add(course.getCourse());
    altitude.add(SpriteAltitude.altitudeOf(kind, frame));
  }

  SpritePose poseOf(SpriteView sprite, int permille) {
    SpriteKind kind = sprite.getKind();
    int frame = sprite.getFrame();
    float turn = 0;
    if (SpriteHeadings.isTurning(kind) && !SpriteHeadings.isTakeOff(kind, frame)) {
      float degrees = heading.meanAt(permille) / HALVES;
      frame = SpriteHeadings.frameOf(degrees);
      turn = SpriteHeadings.turnOf(degrees);
    }
    return new SpritePose(
        x.meanAt(permille), y.meanAt(permille), frame, turn, altitude.meanAt(permille));
  }
}
