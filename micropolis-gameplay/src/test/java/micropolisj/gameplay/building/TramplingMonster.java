package micropolisj.gameplay.building;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.sprite.MonsterSprite;

/** A monster whose next step puts its feet on the center of a zone. */
final class TramplingMonster {

  private static final int PIXELS = 16;

  /** A step to the north east moves two pixels, and the feet are eight pixels north. */
  private static final int STRIDE = 2;

  private static final int FEET = 8;

  private TramplingMonster() {}

  static void step(CityParts parts, int x, int y) {
    MonsterSprite monster = new MonsterSprite(parts, x, y);
    monster.setFrame(1);
    monster.setX(x * PIXELS + PIXELS / 2 - STRIDE);
    monster.setY(y * PIXELS + PIXELS / 2 + FEET + STRIDE);
    monster.setDestX(0);
    monster.setDestY(0);
    monster.move();
  }
}
