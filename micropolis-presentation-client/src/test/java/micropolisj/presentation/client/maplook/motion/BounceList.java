package micropolisj.presentation.client.maplook.motion;

import java.util.ArrayList;
import java.util.List;

/** Collects the bounces of a feedback. */
final class BounceList implements BounceSink {
  private final List<Bounce> bounces = new ArrayList<>();

  List<Bounce> bouncesOf(BuildFeedback feedback) {
    bounces.clear();
    feedback.forEachBounce(this);
    return bounces;
  }

  @Override
  public void bounce(int x, int y, int width, int height, float scale) {
    bounces.add(new Bounce(x, y, width, height, scale));
  }
}
