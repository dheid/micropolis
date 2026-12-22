// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.sprite;

import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/**
 * Implements the helicopter. The helicopter appears if the city contains an airport. It usually
 * flies to the location in the city with the highest traffic density, but sometimes flies to other
 * locations.
 */
public final class HelicopterSprite extends Sprite implements Checkpointed {
  private final OverlayScans scans;
  private final CitySettings settings;
  private static final int[] CD_X = {0, 0, 3, 5, 3, 0, -3, -5, -3};

  private static final int[] CD_Y = {0, -5, -3, 0, 3, 5, 3, 0, -3};

  private static final int TILE_PIXELS = 16;
  private static final int SOUND_FREQ = 200;
  private static final int LANDING_DISTANCE = 30;
  private static final int ARRIVAL_DISTANCE = 50;

  private int origX;

  private int origY;

  @Setter private int destX;

  @Setter private int destY;

  private int count;

  public HelicopterSprite(CityParts parts, int xpos, int ypos) {
    super(parts, SpriteKind.COP);
    scans = parts.getScans();
    settings = parts.getSettings();
    setX(centerOf(xpos));
    setY(centerOf(ypos));
    setWidth(32);
    setHeight(32);
    setOffx(-16);
    setOffy(-16);

    chooseDestination();

    origX = getX();
    origY = getY();
    count = 1500;
    setFrame(5);
  }

  @Override
  protected void moveImpl() {
    if (count > 0) {
      count--;
    }

    if (count == 0) {
      headForTarget();
      if (getDis(getX(), getY(), origX, origY) < LANDING_DISTANCE) {
        // made it back to airport, go ahead and land.
        setFrame(0);
        return;
      }
    } else if (settings.has(CityRule.STEADY_COURSES)
        && getDis(getX(), getY(), destX, destY) < ARRIVAL_DISTANCE) {
      // the original circles there until it returns
      chooseDestination();
    }

    if (getClock().getAcycle() % SOUND_FREQ == 0) {
      reportHeavyTraffic();
    }

    int z = getFrame();
    if (getClock().getAcycle() % 3 == 0 && !keepsHeading(z)) {
      int d = getDir(getX(), getY(), destX, destY);
      z = turnTo(z, d);
      setFrame(z);
    }
    setX(getX() + CD_X[z]);
    setY(getY() + CD_Y[z]);
  }

  /** Sends the helicopter to the center of a tile. */
  void flyTo(int xpos, int ypos) {
    destX = centerOf(xpos);
    destY = centerOf(ypos);
  }

  private static int centerOf(int tile) {
    return tile * TILE_PIXELS + TILE_PIXELS / 2;
  }

  private void chooseDestination() {
    flyTo(getRandom().nextInt(getMap().getWidth()), getRandom().nextInt(getMap().getHeight()));
  }

  private boolean keepsHeading(int heading) {
    return settings.has(CityRule.STEADY_COURSES)
        && Courses.isGoodFor(CD_X[heading], CD_Y[heading], destX - getX(), destY - getY());
  }

  /** Attracts the copter to monster and tornado, so that it blows up more often. */
  private void headForTarget() {
    Sprite target = getSprites().find(SpriteKind.GOD);
    if (target == null) {
      target = getSprites().find(SpriteKind.TOR);
    }
    if (target != null) {
      destX = target.getX();
      destY = target.getY();
    } else {
      destX = origX;
      destY = origY;
    }
  }

  /** Sends a report if the copter hovers over an area with much traffic. */
  private void reportHeavyTraffic() {
    int xpos = toTile(getX());
    int ypos = toTile(getY());

    if (scans.getTrafficDensity(xpos, ypos) > 170 && getRandom().nextInt(8) == 0) {
      getEvents().cityMessage(MicropolisMessage.HEAVY_TRAFFIC_REPORT, new CityLocation(xpos, ypos));
      getEvents().citySound(Sound.HEAVYTRAFFIC, new CityLocation(xpos, ypos));
    }
  }

  @Override
  public void sync(StateCursor state) {
    origX = state.sync(origX);
    origY = state.sync(origY);
    destX = state.sync(destX);
    destY = state.sync(destY);
    count = state.sync(count);
  }
}
