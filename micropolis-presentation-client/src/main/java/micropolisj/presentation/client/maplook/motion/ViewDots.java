package micropolisj.presentation.client.maplook.motion;

import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.particle.ParticleSink;

/**
 * Hands a dot that lies at a point of the map to the sink of the particle layer, as parts of the
 * view, when it is in view.
 */
final class ViewDots {
  private static final float SIXTEENTHS = 16f;

  private ViewDots() {}

  /**
   * Gives the dot of {@code size} tile pixels (16 to a tile) and the color {@code argb}, whose
   * middle is at {@code tileX, tileY} in tiles of the map, to {@code sink}, unless it lies outside
   * {@code view} or the view has no size.
   */
  static void place(
      MapView view, float tileX, float tileY, float size, int argb, ParticleSink sink) {
    if (view.getWidth() <= 0 || view.getHeight() <= 0) {
      return;
    }
    float edge = size * view.getTileSize() / SIXTEENTHS;
    float left = tileX * view.getTileSize() - view.getOriginX() - edge / 2;
    float top = tileY * view.getTileSize() - view.getOriginY() - edge / 2;
    if (left + edge < 0 || top + edge < 0 || left > view.getWidth() || top > view.getHeight()) {
      return;
    }
    sink.dot(left / view.getWidth(), top / view.getHeight(), size, argb);
  }
}
