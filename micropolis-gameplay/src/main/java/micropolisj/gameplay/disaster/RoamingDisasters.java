// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.disaster;

import static micropolisj.foundation.map.TileConstants.RIVER;

import java.util.random.RandomGenerator;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityEvents;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.sprite.MonsterSprite;
import micropolisj.gameplay.sprite.Sprites;
import micropolisj.gameplay.sprite.TornadoSprite;

/** The disasters that wander across the city as sprites. */
public final class RoamingDisasters {
  /** The original reports the monster this many tiles east of the spot it was called to. */
  private static final int REPORT_EAST = 5;

  private final CityParts parts;
  private final CityMap map;
  private final RandomGenerator random;
  private final Sprites sprites;
  private final CityEvents events;
  private final OverlayScans scans;

  public RoamingDisasters(CityParts parts) {
    this.parts = parts;
    map = parts.getMap();
    random = parts.getRandom();
    sprites = parts.getSprites();
    events = parts.getCityEvents();
    scans = parts.getScans();
  }

  public void monster() {
    MonsterSprite monster = (MonsterSprite) sprites.find(SpriteKind.GOD);
    if (monster != null) {
      // already have a monster in town
      monster.setSoundCount(1);
      monster.setCount(1000);
      monster.setFlag(false);
      CityLocation pollution = scans.getLocationOfMaxPollution();
      monster.setDestX(pollution.getX() * 16 + 8);
      monster.setDestY(pollution.getY() * 16 + 8);
      return;
    }

    // try to find a suitable starting spot for monster

    for (int i = 0; i < 300; i++) {
      int x = random.nextInt(map.getWidth() - 19) + 10;
      int y = random.nextInt(map.getHeight() - 9) + 5;
      int t = map.getTile(x, y);
      if (t == RIVER) {
        monsterAt(x, y);
        return;
      }
    }

    // No "nice" location found, so start in the center of the map. The original meant to do this
    // but moved every monster there by a typo (`!done == 0`), which is not reproduced.
    monsterAt(map.getWidth() / 2, map.getHeight() / 2);
  }

  private void monsterAt(int xpos, int ypos) {
    assert !sprites.has(SpriteKind.GOD);
    sprites.add(new MonsterSprite(parts, xpos, ypos));
    events.cityMessage(
        MicropolisMessage.MONSTER_REPORT, new CityLocation(xpos + REPORT_EAST, ypos));
  }

  public void tornado() {
    TornadoSprite tornado = (TornadoSprite) sprites.find(SpriteKind.TOR);
    if (tornado != null) {
      // already have a tornado, so extend the length of the
      // existing tornado
      tornado.setCount(200);
      return;
    }

    // FIXME- this is not exactly like the original code
    int xpos = random.nextInt(map.getWidth() - 19) + 10;
    int ypos = random.nextInt(map.getHeight() - 19) + 10;
    sprites.add(new TornadoSprite(parts, xpos, ypos));
    events.cityMessage(MicropolisMessage.TORNADO_REPORT, new CityLocation(xpos, ypos));
  }
}
