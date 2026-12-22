package micropolisj.presentation.client.maplook.motion;

import micropolisj.presentation.client.maplook.motion.curve.SpritePose;
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses;

/** Sprites that are drawn some sprite units beside their place in the simulation, as on a curve. */
final class DrawnAside {
  private DrawnAside() {}

  static SpritePoses aside(int units) {
    return (sprite, glide) -> {
      SpritePose straight = SpritePoses.straight(sprite, glide);
      return new SpritePose(
          straight.x() + units,
          straight.y(),
          straight.frame(),
          straight.turnDegrees(),
          straight.altitude());
    };
  }
}
