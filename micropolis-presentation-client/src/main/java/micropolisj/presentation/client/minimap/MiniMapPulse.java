package micropolisj.presentation.client.minimap;

/**
 * The ring around a disaster on the small map, which grows and fades, again and again while the
 * disaster lasts.
 *
 * @param radiusTiles the radius of the ring, in tiles
 * @param opacity how visible the ring is, from 0 to 1
 */
public record MiniMapPulse(float radiusTiles, float opacity) {
  /** The radius the ring grows to. */
  public static final int PULSE_TILES = 6;

  /** How long one ring lives. */
  public static final int PULSE_MILLIS = 1200;

  /** The frames a second of the pulse. */
  public static final int PULSE_FRAMES_PER_SECOND = 15;

  /** The ring {@code millis} after the disaster appeared; every {@link #PULSE_MILLIS} a new one. */
  public static MiniMapPulse after(long millis) {
    long inCycle = millis <= 0 ? 0 : (millis - 1) % PULSE_MILLIS + 1;
    float done = inCycle / (float) PULSE_MILLIS;
    return new MiniMapPulse(PULSE_TILES * done, 1f - done);
  }
}
