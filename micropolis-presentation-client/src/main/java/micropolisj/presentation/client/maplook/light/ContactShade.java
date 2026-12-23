package micropolisj.presentation.client.maplook.light;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * The numbers of the contact shadows of the modern mode: a faint, narrow and soft darkening of the
 * land along the edge of the water, as a bank has at its foot. It needs no sun and shows by night
 * too; the decisions live here and the compose module only draws, by the pixels of water the map
 * shows, because a shore is round and bent.
 *
 * <p>Buildings get none: their pictures show a whole lot with lawn or paving up to its border and
 * already have a shadow at the walls, so a shade around the lot made it look like a floating plate.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContactShade {
  /** How far the shade reaches onto the land, in tiles. */
  public static final float REACH = 0.35f;

  /** How dark the land is right at the edge of the water, as the alpha of black. */
  public static final float SHORE_SHADE = 0.0825f;
}
