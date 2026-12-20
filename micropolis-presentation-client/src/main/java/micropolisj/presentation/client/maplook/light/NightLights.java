package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.FULLSTADIUM;
import static micropolisj.foundation.map.TileConstants.PORTBASE;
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

  // a 4x4 zone has its center on the sixth tile (counted from 0: five), as the seaport shows
  private static final int FOUR_BY_FOUR_CENTER = 5;
  private static final int FOUR_BY_FOUR_TILES = 16;
  private static final int SIX_BY_SIX_TILES = 36;

  private static final int PORT_FIRST = PORTBASE;
  private static final int AIRPORT_FIRST = PORT_FIRST + FOUR_BY_FOUR_TILES;
  private static final int AIRPORT_END = AIRPORT_FIRST + SIX_BY_SIX_TILES;
  private static final int STADIUM_FIRST = STADIUM - FOUR_BY_FOUR_CENTER;
  // the stadium with a game, which follows the empty one in the table of tiles
  private static final int STADIUM_END = FULLSTADIUM - FOUR_BY_FOUR_CENTER + FOUR_BY_FOUR_TILES;

  /**
   * The kind of light that the tile gives; a zone glows only where it is {@code powered}, the
   * floodlights of stadium, airport and seaport and the lamps of the roads burn on their own.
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

  private static boolean isFloodlit(int tile) {
    return isIn(tile, PORT_FIRST, AIRPORT_END) || isIn(tile, STADIUM_FIRST, STADIUM_END);
  }

  private static boolean isIn(int tile, int first, int end) {
    return tile >= first && tile < end;
  }
}
