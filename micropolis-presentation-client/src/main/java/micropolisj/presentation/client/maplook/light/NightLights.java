package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * What lights the night of the modern mode: which kind of light a tile gives. The light map of the
 * shader is made from it, one pixel per tile, so the decisions live here and the compose module
 * only draws.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NightLights {
  /** How far the shader looks around a place to widen the light, in tiles. */
  public static final float SPREAD_TILES = 0.75f;

  /**
   * The share of the light at the place itself when the light is widened; the rest is around it.
   */
  public static final float CENTER_SHARE = 0.36f;

  /** How much of the full range the strongest light adds to a pixel. */
  public static final float INTENSITY = 0.5f;

  /**
   * The kind of light that the tile gives; a zone glows only where it is {@code powered}, the
   * floodlights at the center of stadium, airport and seaport and the lamps of the roads burn on
   * their own.
   */
  public static LightKind kindOf(int tile, boolean powered) {
    if (isFloodlit(tile)) {
      return LightKind.FLOODLIGHT;
    }
    if (tile >= ROADBASE && tile < POWERBASE) {
      return LightKind.LAMP;
    }
    if (powered && isZoneCenter(tile)) {
      return LightKind.GLOW;
    }
    return LightKind.NONE;
  }

  // only the center tile of the building shines: one tile per building, so that the lights of its
  // sixteen or thirty-six tiles do not add up to a white wash over it
  private static boolean isFloodlit(int tile) {
    return tile == PORT || tile == AIRPORT || tile == STADIUM || tile == FULLSTADIUM;
  }
}
