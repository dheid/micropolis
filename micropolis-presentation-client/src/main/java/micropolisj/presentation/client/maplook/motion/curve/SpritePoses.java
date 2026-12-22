package micropolisj.presentation.client.maplook.motion.curve;

import micropolisj.foundation.view.SpriteView;
import micropolisj.presentation.client.maplook.SpriteAltitude;
import micropolisj.presentation.client.maplook.SpriteGlide;

/** Where and how each sprite is drawn at one moment. */
@FunctionalInterface
public interface SpritePoses {
  /**
   * How to draw {@code sprite} when {@code glidePermille} thousandths of its current step are over.
   */
  SpritePose poseOf(SpriteView sprite, int glidePermille);

  /**
   * The pose of a sprite without curves: straight between its last and its current position, with
   * its own picture and altitude.
   */
  static SpritePose straight(SpriteView sprite, int glidePermille) {
    return new SpritePose(
        SpriteGlide.between(sprite.getLastX(), sprite.getX(), glidePermille),
        SpriteGlide.between(sprite.getLastY(), sprite.getY(), glidePermille),
        sprite.getFrame(),
        0,
        SpriteAltitude.altitudeOf(sprite.getKind(), sprite.getFrame()));
  }
}
