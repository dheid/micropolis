// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.RIVER;

import java.util.random.RandomGenerator;
import micropolisj.engine.event.MicropolisMessage;

/** The disasters that wander across the city as sprites. */
final class RoamingDisasters {
  private final Micropolis city;
  private final RandomGenerator random;

  RoamingDisasters(Micropolis city) {
    this.city = city;
    this.random = city.getRandom();
  }

  void monster() {
    MonsterSprite monster = (MonsterSprite) city.getSprite(SpriteKind.GOD);
    if (monster != null) {
      // already have a monster in town
      monster.setSoundCount(1);
      monster.setCount(1000);
      monster.setFlag(false);
      monster.setDestX(city.getLocationOfMaxPollution().getX());
      monster.setDestY(city.getLocationOfMaxPollution().getY());
      return;
    }

    // try to find a suitable starting spot for monster

    for (int i = 0; i < 300; i++) {
      int x = random.nextInt(city.getWidth() - 19) + 10;
      int y = random.nextInt(city.getHeight() - 9) + 5;
      int t = city.getTile(x, y);
      if (t == RIVER) {
        monsterAt(x, y);
        return;
      }
    }

    // no "nice" location found, just start in center of map then
    monsterAt(city.getWidth() / 2, city.getHeight() / 2);
  }

  private void monsterAt(int xpos, int ypos) {
    assert !city.hasSprite(SpriteKind.GOD);
    city.addSprite(new MonsterSprite(city, xpos, ypos));
    city.sendMessageAt(MicropolisMessage.MONSTER_REPORT, xpos, ypos);
  }

  void tornado() {
    TornadoSprite tornado = (TornadoSprite) city.getSprite(SpriteKind.TOR);
    if (tornado != null) {
      // already have a tornado, so extend the length of the
      // existing tornado
      tornado.setCount(200);
      return;
    }

    // FIXME- this is not exactly like the original code
    int xpos = random.nextInt(city.getWidth() - 19) + 10;
    int ypos = random.nextInt(city.getHeight() - 19) + 10;
    city.addSprite(new TornadoSprite(city, xpos, ypos));
    city.sendMessageAt(MicropolisMessage.TORNADO_REPORT, xpos, ypos);
  }
}
