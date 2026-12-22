// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static micropolisj.foundation.map.TileConstants.TREEBASE;
import static micropolisj.foundation.map.TileConstants.checkWet;
import static micropolisj.foundation.map.TileConstants.isBridge;
import static micropolisj.foundation.map.TileConstants.isCombustible;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.disaster.Ruins;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.sprite.CrashReports;
import micropolisj.gameplay.sprite.SpriteSpawner;
import micropolisj.gameplay.sprite.Sprites;

/**
 * Represents a mobile entity on the city map, such as a tornado or a train. There can be any number
 * present in a city, and each one gets a chance to act on every tick of the simulation.
 */
public abstract class Sprite implements SpriteView {
  /** The number of compass headings; a heading runs from 1 (north) clockwise to this. */
  protected static final int HEADINGS = 8;

  /** Turns a heading into the opposite one. */
  protected static final int HALF_TURN = HEADINGS / 2;

  private static final int COLLISION_DISTANCE = 30;

  @Getter private final SpriteKind kind;

  // TODO- enforce read-only nature of the following properties
  // (i.e. do not let them be modified directly by other classes)
  @Getter @Setter private int offx;
  @Getter @Setter private int offy;
  @Getter @Setter private int width = 32;
  @Getter @Setter private int height = 32;

  @Getter @Setter private int frame;
  @Getter @Setter private int x;
  @Getter @Setter private int y;

  @Getter @Setter private int lastX;
  @Getter @Setter private int lastY;

  @Getter @Setter private int dir;

  @Getter(AccessLevel.PROTECTED)
  private final CityMap map;

  @Getter(AccessLevel.PROTECTED)
  private final RandomGenerator random;

  @Getter(AccessLevel.PROTECTED)
  private final SimulationClock clock;

  @Getter(AccessLevel.PROTECTED)
  private final CityEvents events;

  @Getter(AccessLevel.PROTECTED)
  private final Sprites sprites;

  private final MapEvents mapEvents;
  private final SpriteSpawner spawner;
  private final Zones zones;
  private final Ruins ruins;

  public Sprite(CityParts parts, SpriteKind kind) {
    map = parts.getMap();
    random = parts.getRandom();
    clock = parts.getClock();
    events = parts.getCityEvents();
    sprites = parts.getSprites();
    mapEvents = parts.getMapEvents();
    spawner = parts.getSpawner();
    zones = parts.getZones();
    ruins = new Ruins(parts.getSettings());
    this.kind = kind;
  }

  /**
   * Computes direction from one point to another.
   *
   * @return integer between 1 and 8, with 1 == north, 3 == east, 5 == south, 7 == west.
   */
  protected static int getDir(int orgX, int orgY, int desX, int desY) {
    int[] gdtab = {0, 3, 2, 1, 3, 4, 5, 7, 6, 5, 7, 8, 1};
    int dispX = desX - orgX;
    int dispY = desY - orgY;

    int z = dispX < 0 ? dispY < 0 ? 11 : 8 : dispY < 0 ? 2 : 5;

    dispX = Math.abs(dispX);
    dispY = Math.abs(dispY);

    if (dispX * 2 < dispY) {
      z++;
    } else if (dispY * 2 < dispX) {
      z--;
    }

    return gdtab[z];
  }

  /** Computes manhatten distance between two points. */
  protected static int getDis(int x0, int y0, int x1, int y1) {
    return Math.abs(x0 - x1) + Math.abs(y0 - y1);
  }

  /**
   * Helper function for rotating a sprite.
   *
   * @param p the sprite's current attitude (1-8)
   * @param d the desired attitude (1-8)
   * @return the new attitude
   */
  protected static int turnTo(int p, int d) {
    if (p == d) {
      return p;
    }
    // turn the shorter way round
    boolean clockwise = p < d == Math.abs(d - p) < HALF_TURN;
    int turned = clockwise ? p + 1 : p - 1;
    return Math.floorMod(turned - 1, HEADINGS) + 1;
  }

  /**
   * Converts a pixel coordinate of a sprite into a tile coordinate. It rounds down as the original
   * does, so that positions left of or above the map stay off the map.
   */
  protected static int toTile(int pixel) {
    return Math.floorDiv(pixel, 16);
  }

  protected int getChar(int x, int y) {
    int xpos = toTile(x);
    int ypos = toTile(y);
    return map.testBounds(xpos, ypos) ? map.getTile(xpos, ypos) : -1;
  }

  /**
   * For subclasses to override. Actually does the movement and animation of this particular sprite.
   * Setting this.frame to zero will cause the sprite to be unallocated.
   */
  protected abstract void moveImpl();

  /** Perform this agent's movement and animation. */
  public void move() {
    lastX = x;
    lastY = y;
    moveImpl();
    mapEvents.report(listener -> listener.spriteMoved(this));
  }

  /** Tells whether this sprite is visible. */
  @Override
  public boolean isVisible() {
    return frame != 0;
  }

  /** Replaces this sprite with an exploding sprite. */
  public void explodeSprite() {
    frame = 0;

    spawner.explodeAt(x, y);
    int xpos = toTile(x);
    int ypos = toTile(y);

    CrashReports.reportFor(kind)
        .ifPresent(message -> events.cityMessage(message, new CityLocation(xpos, ypos)));

    events.citySound(Sound.EXPLOSION_HIGH, new CityLocation(xpos, ypos));
  }

  /**
   * Checks whether another sprite is in collision ranges.
   *
   * @return true iff the sprite is in collision range
   */
  protected boolean checkSpriteCollision(Sprite otherSprite) {
    return isVisible()
        && otherSprite.isVisible()
        && getDis(x, y, otherSprite.x, otherSprite.y) < COLLISION_DISTANCE;
  }

  /** Blows up every airplane, helicopter, ship and train that this sprite runs into. */
  protected void explodeCollidingVehicles() {
    for (Sprite other : sprites.toArray()) {
      if (checkSpriteCollision(other) && isVehicle(other.kind)) {
        other.explodeSprite();
      }
    }
  }

  private static boolean isVehicle(SpriteKind kind) {
    return kind == SpriteKind.AIR
        || kind == SpriteKind.COP
        || kind == SpriteKind.SHI
        || kind == SpriteKind.TRA;
  }

  /**
   * Destroys whatever is at the specified location, replacing it with fire, rubble, or water as
   * appropriate.
   */
  protected void destroyTile(int xpos, int ypos) {
    if (!map.testBounds(xpos, ypos)) {
      return;
    }

    int t = map.getTile(xpos, ypos);

    if (t < TREEBASE) {
      return;
    }
    if (isBridge(t)) {
      map.setTile(xpos, ypos, RIVER);
      return;
    }
    if (!isCombustible(t)) {
      return; // cannot destroy it
    }
    int wreck = checkWet(t) ? RIVER : TINYEXP;
    if (isZoneCenter(t)) {
      if (ruins.isSpared(t)) {
        return;
      }
      zones.kill(xpos, ypos, t);
      if (t > RZB) {
        spawner.explode(xpos, ypos);
      }
      wreck = ruins.ruinOf(t).orElse(wreck);
    }
    map.setTile(xpos, ypos, (char) wreck);
  }
}
