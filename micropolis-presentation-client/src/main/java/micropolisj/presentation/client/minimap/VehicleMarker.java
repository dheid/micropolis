package micropolisj.presentation.client.minimap;

import static micropolisj.foundation.view.SpriteKind.AIR;
import static micropolisj.foundation.view.SpriteKind.COP;
import static micropolisj.foundation.view.SpriteKind.GOD;
import static micropolisj.foundation.view.SpriteKind.SHI;
import static micropolisj.foundation.view.SpriteKind.TOR;
import static micropolisj.foundation.view.SpriteKind.TRA;

import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/**
 * The mark of a vehicle or a moving disaster on the small map, at a place in its pixels at 100 %.
 */
public record VehicleMarker(SpriteKind kind, int x, int y) {
  /** The kinds that are marked; an explosion does not move, and the bus is none of them. */
  public static final List<SpriteKind> KINDS = List.of(TRA, SHI, AIR, COP, GOD, TOR);

  // the units in which sprites are placed
  private static final int UNITS_PER_TILE = 16;

  /** The marks of the sprites that the small map shows. */
  public static List<VehicleMarker> shownOf(SpriteView... sprites) {
    return Arrays.stream(sprites)
        .filter(sprite -> sprite.isVisible() && KINDS.contains(sprite.getKind()))
        .map(VehicleMarker::middleOf)
        .toList();
  }

  private static VehicleMarker middleOf(SpriteView sprite) {
    return new VehicleMarker(
        sprite.getKind(),
        onSmallMap(sprite.getX() + sprite.getOffx() + sprite.getWidth() / 2),
        onSmallMap(sprite.getY() + sprite.getOffy() + sprite.getHeight() / 2));
  }

  private static int onSmallMap(int units) {
    return units * MiniMapScene.TILE_SIZE / UNITS_PER_TILE;
  }
}
