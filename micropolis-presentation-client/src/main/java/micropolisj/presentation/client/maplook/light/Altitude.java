package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the haze and the clouds that the modern mode lays over the map when the player
 * zooms far out, as if the eye rose into the sky (#1210). The strength follows the size of a tile
 * on the screen; the clouds drift with the wind as the cloud shadows do ({@link CloudCourse}), move
 * faster than the map when it scrolls (parallax), clear away around the pointer, and dim and fade
 * with the sun. The shader only draws what is decided here.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Altitude {
  /**
   * From this tile size on the screen (in pixels) the view is from the ground: no haze, no cloud.
   */
  public static final float CLEAR_TILE_PIXELS = 16f;

  /** At this tile size and below the haze and the clouds are at full strength. */
  public static final float HIGH_TILE_PIXELS = 4f;

  /** The most the even haze whitens the map, as the alpha of white. */
  public static final float MAX_HAZE = 0.1f;

  /** The most a cloud covers what lies under it, so the map never disappears. */
  public static final float MAX_CLOUD_OPACITY = 0.6f;

  /**
   * How much faster the field of clouds moves than the map when the player scrolls: a cloud is
   * higher up, so it passes the eye faster.
   */
  public static final float PARALLAX = 1.3f;

  /** Within this distance of the pointer (in tiles) no cloud lies, so that nothing is hidden. */
  public static final float CLEAR_CORE_TILES = 3f;

  /** From this distance of the pointer (in tiles) the clouds are at full strength again. */
  public static final float CLEAR_RADIUS_TILES = 6f;

  /**
   * The density of the noise below which there is no cloud; with the noise of the cloud shadows
   * about a fifth of the map lies above it.
   */
  public static final float COVER_FROM = 0.7f;

  /** The density of the noise from which a cloud is at its thickest; the edge between is soft. */
  public static final float COVER_TO = 0.82f;

  /** How bright the clouds are at night, as the share of their color by day. */
  private static final float NIGHT_BRIGHTNESS = 0.3f;

  /** How opaque the clouds are at night, as the share of their opacity by day. */
  private static final float NIGHT_OPACITY = 0.5f;

  /**
   * How strong the haze and the clouds are for a tile of {@code tilePixels} pixels on the screen: 0
   * from {@link #CLEAR_TILE_PIXELS}, 1 up to {@link #HIGH_TILE_PIXELS}, linear between.
   */
  public static float strengthOf(float tilePixels) {
    return Math.clamp(
        (CLEAR_TILE_PIXELS - tilePixels) / (CLEAR_TILE_PIXELS - HIGH_TILE_PIXELS), 0f, 1f);
  }

  /**
   * How far further than the map the field of clouds has moved when the map has moved by {@code
   * scrollTiles}, in tiles.
   */
  public static float parallaxShiftTiles(float scrollTiles) {
    return (PARALLAX - 1f) * scrollTiles;
  }

  /**
   * How much of a cloud shows at {@code distanceTiles} from the pointer: 0 up to {@link
   * #CLEAR_CORE_TILES}, 1 from {@link #CLEAR_RADIUS_TILES}, linear between.
   */
  public static float clearanceAt(float distanceTiles) {
    return Math.clamp(
        (distanceTiles - CLEAR_CORE_TILES) / (CLEAR_RADIUS_TILES - CLEAR_CORE_TILES), 0f, 1f);
  }

  /** The gray of the clouds: white in the full sun, dim without it ({@code sunLevel} 0 to 1). */
  public static float brightnessOf(float sunLevel) {
    return mixWithSun(NIGHT_BRIGHTNESS, sunLevel);
  }

  /** The share of the opacity of the clouds that is left under {@code sunLevel} (0 to 1). */
  public static float opacityOf(float sunLevel) {
    return mixWithSun(NIGHT_OPACITY, sunLevel);
  }

  private static float mixWithSun(float atNight, float sunLevel) {
    return atNight + (1f - atNight) * Math.clamp(sunLevel, 0f, 1f);
  }
}
