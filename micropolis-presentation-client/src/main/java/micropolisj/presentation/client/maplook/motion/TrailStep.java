package micropolisj.presentation.client.maplook.motion;

/** Receives each point along the way of a sprite where a trace is left. */
@FunctionalInterface
interface TrailStep {

  /** A point in sprite units. */
  void leaveAt(float x, float y);
}
