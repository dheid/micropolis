// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.FIRE;
import static micropolisj.engine.map.TileConstants.isArsonable;

import java.util.List;
import java.util.random.RandomGenerator;
import micropolisj.engine.event.MicropolisMessage;

/** Lets disasters strike by chance, more often at higher difficulty. */
final class RandomDisasters {
  /** One in how many simulation cycles has a disaster, by game level. */
  private static final int[] CHANCE_BY_LEVEL = {480, 240, 60};

  /** Only a polluted city attracts the monster. */
  private static final int MONSTER_POLLUTION = 60;

  private final Micropolis city;
  private final Disasters disasters;
  private final RandomGenerator random;

  /** The equally likely outcomes of a strike; one of them passes without a disaster. */
  private final List<Runnable> outcomes;

  RandomDisasters(Micropolis city, Disasters disasters) {
    this.city = city;
    this.disasters = disasters;
    this.random = city.getRandom();
    this.outcomes =
        List.of(
            this::setFire,
            this::setFire,
            disasters::flood,
            disasters::flood,
            () -> {},
            disasters::tornado,
            disasters::earthquake,
            this::provokeMonster,
            this::provokeMonster);
  }

  void strike() {
    disasters.recede();
    if (city.getOptions().noDisasters()
        || random.nextInt(CHANCE_BY_LEVEL[city.getOptions().gameLevel()] + 1) != 0) {
      return;
    }
    outcomes.get(random.nextInt(outcomes.size())).run();
  }

  private void setFire() {
    int x = random.nextInt(city.getWidth());
    int y = random.nextInt(city.getHeight());

    if (isArsonable(city.getTile(x, y))) {
      city.setTile(x, y, (char) (FIRE + random.nextInt(8)));
      city.sendMessageAt(MicropolisMessage.FIRE_REPORT, x, y);
    }
  }

  private void provokeMonster() {
    if (city.getPollutionAverage() > MONSTER_POLLUTION) {
      disasters.monster();
    }
  }
}
