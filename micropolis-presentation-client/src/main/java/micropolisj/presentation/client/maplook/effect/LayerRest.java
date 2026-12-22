package micropolisj.presentation.client.maplook.effect;

import lombok.Getter;

/**
 * Tells by time whether keeping the drawing of a layer of the map as a texture pays: it does for a
 * layer whose content rests, and costs more than it saves for one that changes in every frame.
 */
public final class LayerRest {
  private static final long REST_MILLIS = 100;

  private boolean drawn;
  private long lastMillis;

  @Getter private boolean resting;

  /** Notes that the layer is drawn anew at {@code nowMillis}. */
  public void record(long nowMillis) {
    resting = drawn && nowMillis - lastMillis >= REST_MILLIS;
    drawn = true;
    lastMillis = nowMillis;
  }
}
