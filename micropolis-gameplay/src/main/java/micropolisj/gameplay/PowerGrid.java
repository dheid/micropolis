// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.power.PlantCount;
import micropolisj.gameplay.power.PlantFinder;
import micropolisj.gameplay.power.PowerLossNotice;
import micropolisj.gameplay.power.PowerTally;
import micropolisj.gameplay.power.PowerWalkMemory;
import micropolisj.gameplay.power.SeparateGrids;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.PowerSupply;

/** Distributes the power of the plants along the conducting tiles. */
public final class PowerGrid implements Checkpointed, PowerSupply {
  private final PowerTally tally = new PowerTally();
  private static final int NORTH = 0;
  private static final int STAY = 4;

  /** Offsets of the neighbors to the north, east, south and west, and of the tile itself. */
  private static final int[] DX = {0, 1, 0, -1, 0};

  private static final int[] DY = {-1, 0, 1, 0, 0};

  /** A line continues in one direction and may branch off in a second one. */
  private static final int BRANCHING = 2;

  private final CityMap map;
  private final Census census;
  private final CityEvents events;
  private final CitySettings settings;
  private final boolean[][] powered;

  @Getter private final List<CityLocation> plants = new ArrayList<>();

  /** Says when zones lose their power. */
  @Getter private final PowerLossNotice lossNotice;

  /**
   * The places in {@link #plants} that {@link #addPlant} added, so that a repeated scan adds none.
   */
  private final boolean[][] listed;

  /**
   * The places where a line branched off and that still have a neighbor to follow, as {@code y *
   * width + x}, the last one first. Numbers in an array made once, because the scan finds hundreds
   * of them every week. A tile gets power after every branch that is remembered, so there are never
   * more branches than tiles.
   */
  private final int[] branches;

  private final NearestPowerWalk nearestWalk;

  private final SeparateGrids separateGrids;

  /** The last walk, so that {@link #distribute} makes none that would only repeat it. */
  @Getter private final PowerWalkMemory walkMemory;

  /** The plants of the grid being walked, taken from the listed ones. */
  private final List<CityLocation> gridPlants = new ArrayList<>();

  private int branchCount;

  PowerGrid(CityMap map, Census census, CityEvents events, CitySettings settings) {
    this.settings = settings;
    this.map = map;
    this.census = census;
    this.events = events;
    powered = new boolean[map.getHeight()][map.getWidth()];
    listed = new boolean[map.getHeight()][map.getWidth()];
    branches = new int[map.getHeight() * map.getWidth() + 1];
    nearestWalk = new NearestPowerWalk(map);
    separateGrids = new SeparateGrids(map);
    walkMemory = new PowerWalkMemory(map, settings);
    lossNotice =
        new PowerLossNotice(map, events, () -> settings.getOptions().mode() == GameMode.MODERN);
  }

  /** Distributes the power of the counted plants and reports a brownout if it does not suffice. */
  void scan() {
    PlantCount counted =
        new PlantCount(
            census.get(CensusCounter.COAL_PLANT),
            census.get(CensusCounter.NUCLEAR_PLANT),
            census.get(CensusCounter.WIND_PLANT),
            census.get(CensusCounter.SOLAR_PLANT));
    if (!distribute(counted.capacity())) {
      events.cityMessage(MicropolisMessage.BROWNOUTS_REPORT, null);
    }
  }

  /**
   * Lists the plant at a place once, until the list is forgotten or the plant is followed, so that
   * a scan that meets a plant again allocates nothing.
   */
  public void addPlant(int x, int y) {
    if (!listed[y][x]) {
      listed[y][x] = true;
      plants.add(new CityLocation(x, y));
    }
  }

  /** Forgets the listed plants, before the next scan lists them again. */
  public void forgetPlants() {
    plants.clear();
    for (boolean[] row : listed) {
      Arrays.fill(row, false);
    }
  }

  /** Finds and counts the plants of a loaded map and distributes their power. */
  void restore() {
    census.clear(CensusCounter.COAL_PLANT);
    census.clear(CensusCounter.NUCLEAR_PLANT);
    census.clear(CensusCounter.WIND_PLANT);
    census.clear(CensusCounter.SOLAR_PLANT);
    forgetPlants();
    // the loaded tiles are written before the map is told that it changed
    walkMemory.forget();
    List<CityLocation> found = new ArrayList<>();
    PlantCount counted = PlantFinder.find(map, found);
    census.add(CensusCounter.COAL_PLANT, counted.coal());
    census.add(CensusCounter.NUCLEAR_PLANT, counted.nuclear());
    census.add(CensusCounter.WIND_PLANT, counted.wind());
    census.add(CensusCounter.SOLAR_PLANT, counted.solar());
    for (CityLocation plant : found) {
      addPlant(plant.getX(), plant.getY());
    }
    scan();
  }

  @Override
  public int getPowerCapacity() {
    return tally.getPowerCapacity();
  }

  @Override
  public int getPowerUse() {
    return tally.getPowerUse();
  }

  @Override
  public int getPowerUsePercent() {
    return tally.getPowerUsePercent();
  }

  boolean isPowered(int x, int y) {
    return powered[y][x];
  }

  /**
   * Follows the lines from all plants, using up to {@code capacity} tiles of power.
   *
   * @return false if the capacity did not suffice
   */
  boolean distribute(int capacity) {
    return distribute(capacity, listed, plants);
  }

  /**
   * Follows the lines from the given plants, which the walk takes out of the list and out of the
   * marks that list them, so that the scan after an action of the player has plants of its own and
   * leaves those of the map scan alone. With {@code SEPARATE_POWER_GRIDS} every grid gets the
   * capacity of its own plants, and {@code capacity} is not used.
   *
   * <p>A walk that would repeat the last one is not made, because it would find what {@code
   * powered} and the tally still hold: the plants leave the list and lose their marks all the same.
   * A walk that ran out of power is always made again, so that every shortage is reported.
   *
   * @return false if the capacity did not suffice
   */
  public boolean distribute(int capacity, boolean[][] marks, List<CityLocation> fromPlants) {
    if (walkMemory.isRepeat(capacity, fromPlants)) {
      while (!fromPlants.isEmpty()) {
        CityLocation plant = fromPlants.removeLast();
        marks[plant.getY()][plant.getX()] = false;
      }
      return true;
    }
    walkMemory.record(capacity, fromPlants);
    boolean enough = walk(capacity, marks, fromPlants);
    walkMemory.setSufficed(enough);
    return enough;
  }

  private boolean walk(int capacity, boolean[][] marks, List<CityLocation> fromPlants) {
    for (boolean[] row : powered) {
      Arrays.fill(row, false);
    }

    // Note: without SEPARATE_POWER_GRIDS, brownouts are based on total number of power plants,
    // not the number of powerplants connected to your map.
    int left = capacity;
    branchCount = 0;
    tally.clear();

    if (settings.has(CityRule.NEAREST_POWER_FIRST)) {
      if (!settings.has(CityRule.SEPARATE_POWER_GRIDS)) {
        left = nearestWalk.walk(fromPlants, marks, powered, capacity);
        tally.add(capacity, left);
        return left >= 0;
      }
      boolean enough = true;
      while (!fromPlants.isEmpty()) {
        int gridCapacity = separateGrids.takeFirstGrid(fromPlants, marks, gridPlants);
        int gridLeft = nearestWalk.walk(gridPlants, marks, powered, gridCapacity);
        tally.add(gridCapacity, gridLeft);
        enough &= gridLeft >= 0;
      }
      return enough;
    }

    // This is kind of odd algorithm, but I haven't the heart to rewrite it at
    // this time.
    while (left >= 0 && (branchCount > 0 || !fromPlants.isEmpty())) {
      // the branch found last, or the plant found last once no branch is left
      int place;
      if (branchCount > 0) {
        branchCount--;
        place = branches[branchCount];
      } else {
        CityLocation plant = fromPlants.removeLast();
        marks[plant.getY()][plant.getX()] = false;
        place = plant.getY() * map.getWidth() + plant.getX();
      }
      left = follow(place % map.getWidth(), place / map.getWidth(), left);
    }
    tally.add(capacity, left);
    return left >= 0;
  }

  /**
   * Powers one line from the given place to its end, remembering the branches.
   *
   * @return the capacity left, negative if it ran out
   */
  private int follow(int startX, int startY, int capacity) {
    int x = startX;
    int y = startY;
    int left = capacity;
    int direction = STAY;
    int connections;
    do {
      left--;
      if (left < 0) {
        return left;
      }
      // the neighbor that needs power lies on the map, as the place of a plant does
      x += DX[direction];
      y += DY[direction];
      powered[y][x] = true;

      connections = 0;
      for (int dir = NORTH; dir < STAY && connections < BRANCHING; dir++) {
        if (nearestWalk.needsPower(powered, x + DX[dir], y + DY[dir])) {
          connections++;
          direction = dir;
        }
      }
      if (connections == BRANCHING) {
        branches[branchCount] = y * map.getWidth() + x;
        branchCount++;
      }
    } while (connections != 0);
    return left;
  }

  /** The capacity and the use, which checkpoints of earlier layouts do not hold. */
  public void syncSupply(StateCursor state) {
    state.since(StateLayout.POWER_SUPPLY, tally, tally::clear);
    if (state.isReading()) {
      walkMemory.forget();
    }
  }

  /** What the last scan powered and the plants the map scan has found since. */
  @Override
  public void sync(StateCursor state) {
    int count = state.syncCount(plants.size());
    if (state.isReading()) {
      plants.clear();
      IntStream.range(0, count)
          .forEach(i -> {
            int x = state.sync(0);
            int y = state.sync(0);
            checkState(y >= 0 && y < powered.length && x >= 0 && x < powered[y].length);
            addPlant(x, y);
          });
    } else {
      for (CityLocation plant : plants) {
        state.sync(plant.getX());
        state.sync(plant.getY());
      }
    }
    for (boolean[] row : powered) {
      for (int x = 0; x < row.length; x++) {
        row[x] = state.sync(row[x]);
      }
    }
    if (state.isReading()) {
      walkMemory.forget();
    }
  }
}
