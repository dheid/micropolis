package micropolisj.presentation.client.maplook;

/**
 * One burst of a {@link FireworkShow}: when it bursts after the start of the show, where in the
 * shown view (0 to 1 from the left and the top), its color, and a number that makes its sparks
 * differ from those of the other bursts.
 */
public record FireworkBurst(int startMillis, float x, float y, int argb, float seed) {
  /**
   * The part of its life that is over at {@code millis} after the start of the show, from 0 to 1,
   * or -1 before it starts and after it ends.
   */
  public float ageAt(int millis) {
    int alive = millis - startMillis;
    if (alive < 0 || alive > FireworkShow.BURST_MILLIS) {
      return -1;
    }
    return (float) alive / FireworkShow.BURST_MILLIS;
  }
}
