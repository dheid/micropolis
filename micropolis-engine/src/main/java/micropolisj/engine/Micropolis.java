// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.engine.map.TileConstants.ALLBITS;
import static micropolisj.engine.map.TileConstants.COMBASE;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.INDBASE;
import static micropolisj.engine.map.TileConstants.LOMASK;
import static micropolisj.engine.map.TileConstants.NUCLEAR;
import static micropolisj.engine.map.TileConstants.PORTBASE;
import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static micropolisj.engine.map.TileConstants.PWRBIT;
import static micropolisj.engine.map.TileConstants.RESCLR;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static micropolisj.engine.map.TileConstants.commercialZonePop;
import static micropolisj.engine.map.TileConstants.getDescriptionNumber;
import static micropolisj.engine.map.TileConstants.getPollutionValue;
import static micropolisj.engine.map.TileConstants.getTileBehavior;
import static micropolisj.engine.map.TileConstants.industrialZonePop;
import static micropolisj.engine.map.TileConstants.isConstructed;
import static micropolisj.engine.map.TileConstants.isZoneCenter;
import static micropolisj.engine.map.TileConstants.residentialZonePop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import micropolisj.engine.economy.BudgetBasis;
import micropolisj.engine.economy.BudgetCalculation;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.economy.TaxCollector;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityDimension;
import micropolisj.engine.map.CityLocation;
import micropolisj.engine.map.TileSpec;
import micropolisj.engine.map.Tiles;
import micropolisj.engine.persistence.AtomicFile;
import micropolisj.engine.persistence.CityFileBytes;
import micropolisj.engine.persistence.CityFileCodec;
import micropolisj.engine.persistence.CityFileFormatException;
import micropolisj.engine.persistence.CityRecord;
import micropolisj.engine.persistence.MapSanitizer;
import micropolisj.engine.setting.Speed;
import micropolisj.engine.statistics.FinancialHistory;
import micropolisj.engine.statistics.History;
import micropolisj.engine.tool.ToolEffect;
import org.jspecify.annotations.Nullable;

/**
 * The main simulation engine for Micropolis. The front-end should call animate() periodically to
 * move the simulation forward in time.
 */
public final class Micropolis {
  public static final int CENSUSRATE = 4;
  private static final int DEFAULT_WIDTH = 120;

  // half-size arrays
  private static final int DEFAULT_HEIGHT = 100;
  // quarter-size arrays
  // eighth-size arrays
  @Getter private final CityBudget budget = new CityBudget();
  @Getter private final CityEval evaluation;
  @Getter private final History history = new History();
  @Getter private final List<FinancialHistory> financialHistory = new ArrayList<>();
  @Getter private final RandomGenerator random;
  private final Sprites sprites = new Sprites();
  private final SpriteSpawner spriteSpawner;
  private final Zones zones;
  private final CityEvents cityEvents = new CityEvents();
  private final MapEvents mapEvents = new MapEvents();
  private final SimulationClock clock = new SimulationClock();
  private final TaxCollector taxCollector = new TaxCollector(budget);
  private final Demand valves = new Demand();

  /** How much the city wants more zones. */
  @Getter private final DemandView demand = valves;

  private final Advisor advisor;
  @Getter private CityOptions options = CityOptions.initial();

  /** Counts during the map scan; the tile behaviors add to it. */
  @Getter(AccessLevel.PACKAGE)
  private final Census counting = new Census();

  /** The numbers of the last map scan. */
  @Getter private final CensusView census = new ReadOnlyCensus(counting);

  /**
   * For each 2x2 section of the city, the pollution level of the city (0-255). 0 is no pollution;
   * 255 is maximum pollution. Updated each cycle by ptlScan(); affects land value.
   */
  @Getter private int[][] pollutionMem;

  /**
   * For each 2x2 section of the city, the crime level of the city (0-250). 0 is no crime; 250 is
   * maximum crime. Updated each cycle by crimeScan(); affects land value.
   */
  @Getter private int[][] crimeMem;

  /**
   * For each 2x2 section of the city, the population density (0-?). Used for map overlays and as a
   * factor for crime rates.
   */
  @Getter private int[][] popDensity;

  /**
   * For each 8x8 section of the city, the rate of growth. Capped to a number between -200 and 200.
   * Used for reporting purposes only; the number has no affect.
   */
  @Getter private int[][] rateOGMem; // rate of growth?

  @Getter private int[][] fireRate; // firestations reach- used for overlay graphs
  @Getter private int[][] policeMapEffect; // police stations reach- used for overlay graphs
  @Getter private int centerMassX;
  @Getter private int centerMassY;
  // full size arrays
  @Getter private char[][] map;
  @Getter private int[][] fireStMap; // firestations- cleared and rebuilt each sim cycle
  @Getter private int[][] policeMap; // police stations- cleared and rebuilt each sim cycle

  /**
   * For each 8x8 section of city, this is an integer between 0 and 64, with higher numbers being
   * closer to the center of the city.
   */
  @Getter private int[][] comRate;

  @Getter private int totalPop;
  @Getter private int crimeAverage;
  @Getter private int pollutionAverage;
  @Getter private int landValueAverage;
  @Getter @Setter private int trafficAverage;
  private final Disasters disasters;
  private final RandomDisasters randomDisasters;
  private PowerGrid powerGrid;

  /**
   * For each 2x2 section of the city, the land value of the city (0-250). 0 is lowest land value;
   * 250 is maximum land value. Updated each cycle by ptlScan().
   */
  private int[][] landValueMem;

  /**
   * For each 2x2 section of the city, the traffic density (0-255). If less than 64, no cars are
   * animated. If between 64 and 192, then the "light traffic" animation is used. If 192 or higher,
   * then the "heavy traffic" animation is used.
   */
  private int[][] trfDensity;

  /**
   * For each 4x4 section of the city, an integer representing the natural land features in the
   * vicinity of this part of the city.
   */
  private int[][] terrainMem;

  private int pollutionMaxLocationX;
  private int pollutionMaxLocationY;
  private int crimeRamp;
  private int polluteRamp;
  private Map<String, TileBehavior> tileBehaviors;

  /**
   * Creates a city using the given source of randomness. Pass a seeded generator (e.g. {@code new
   * Random(42)}) for a reproducible simulation.
   */
  public Micropolis(RandomGenerator random) {
    spriteSpawner = new SpriteSpawner(this, sprites);
    zones = new Zones(this);
    advisor = new Advisor(counting, valves, budget, cityEvents);
    this.random = checkNotNull(random, "random");
    evaluation = new CityEval(this);
    disasters = new Disasters(this);
    randomDisasters = new RandomDisasters(this, disasters);
    init(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    initTileBehaviors();
  }

  private static int[][] doSmooth(int[][] tem) {
    int h = tem.length;
    int w = tem[0].length;
    int[][] tem2 = new int[h][w];

    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        int z = tem[y][x];
        if (x > 0) {
          z += tem[y][x - 1];
        }
        if (x + 1 < w) {
          z += tem[y][x + 1];
        }
        if (y > 0) {
          z += tem[y - 1][x];
        }
        if (y + 1 < h) {
          z += tem[y + 1][x];
        }
        z /= 4;
        if (z > 255) {
          z = 255;
        }
        tem2[y][x] = z;
      }
    }

    return tem2;
  }

  private static int[][] smoothFirePoliceMap(int[][] omap) {
    int smX = omap[0].length;
    int smY = omap.length;
    int[][] nmap = new int[smY][smX];
    for (int sy = 0; sy < smY; sy++) {
      for (int sx = 0; sx < smX; sx++) {
        int edge = 0;
        if (sx > 0) {
          edge += omap[sy][sx - 1];
        }
        if (sx + 1 < smX) {
          edge += omap[sy][sx + 1];
        }
        if (sy > 0) {
          edge += omap[sy - 1][sx];
        }
        if (sy + 1 < smY) {
          edge += omap[sy + 1][sx];
        }
        edge = edge / 4 + omap[sy][sx];
        // unsigned shift: the average stays correct if the sum overflows (values are never
        // negative)
        nmap[sy][sx] = edge >>> 1;
      }
    }
    return nmap;
  }

  private static int[][] smoothTerrain(int[][] qtem) {
    int qwx = qtem[0].length;
    int qwy = qtem.length;

    int[][] mem = new int[qwy][qwx];
    for (int y = 0; y < qwy; y++) {
      for (int x = 0; x < qwx; x++) {
        int z = 0;
        if (x > 0) {
          z += qtem[y][x - 1];
        }
        if (x + 1 < qwx) {
          z += qtem[y][x + 1];
        }
        if (y > 0) {
          z += qtem[y - 1][x];
        }
        if (y + 1 < qwy) {
          z += qtem[y + 1][x];
        }
        mem[y][x] = z / 4 + qtem[y][x] / 2;
      }
    }
    return mem;
  }

  public void spend(int amount) {
    budget.setTotalFunds(budget.getTotalFunds() - amount);
    cityEvents.fundsChanged();
  }

  private void init(int width, int height) {
    map = new char[height][width];
    powerGrid = new PowerGrid(this, width, height);

    int hX = (width + 1) / 2;
    int hY = (height + 1) / 2;

    landValueMem = new int[hY][hX];
    pollutionMem = new int[hY][hX];
    crimeMem = new int[hY][hX];
    popDensity = new int[hY][hX];
    trfDensity = new int[hY][hX];

    int qX = (width + 3) / 4;
    int qY = (height + 3) / 4;

    terrainMem = new int[qY][qX];

    int smX = (width + 7) / 8;
    int smY = (height + 7) / 8;

    rateOGMem = new int[smY][smX];
    fireStMap = new int[smY][smX];
    policeMap = new int[smY][smX];
    policeMapEffect = new int[smY][smX];
    fireRate = new int[smY][smX];
    comRate = new int[smY][smX];

    centerMassX = hX;
    centerMassY = hY;
  }

  void fireEarthquakeStarted() {
    mapEvents.earthquakeStarted();
  }

  public void fireEvaluationChanged() {
    cityEvents.evaluationChanged();
  }

  void fireSpriteMoved(Sprite sprite) {
    mapEvents.spriteMoved(sprite);
  }

  public void fireWholeMapChanged() {
    mapEvents.wholeMapChanged();
  }

  public void addListener(CityListener l) {
    cityEvents.add(l);
  }

  public void removeListener(CityListener l) {
    cityEvents.remove(l);
  }

  public void addEarthquakeListener(EarthquakeListener l) {
    mapEvents.add(l);
  }

  public void removeEarthquakeListener(EarthquakeListener l) {
    mapEvents.remove(l);
  }

  public void addMapListener(MapListener l) {
    mapEvents.add(l);
  }

  public void removeMapListener(MapListener l) {
    mapEvents.remove(l);
  }

  public int getWidth() {
    return map[0].length;
  }

  public int getHeight() {
    return map.length;
  }

  public char getTile(int xpos, int ypos) {
    return (char) (map[ypos][xpos] & LOMASK);
  }

  private char getTileRaw(int xpos, int ypos) {
    return map[ypos][xpos];
  }

  private boolean isTileDozeable(int xpos, int ypos) {
    return new ToolEffect(this, xpos, ypos).isTileDozeable();
  }

  public boolean isTilePowered(int xpos, int ypos) {
    return (getTileRaw(xpos, ypos) & PWRBIT) == PWRBIT;
  }

  /** Note: this method clears the PWRBIT of the given location. */
  public void setTile(int xpos, int ypos, char newTile) {
    // check to make sure we aren't setting an upper bit using
    // this method
    assert (newTile & LOMASK) == newTile;

    replaceTile(xpos, ypos, newTile);
  }

  /** Changes the kind of a tile but keeps its flags, such as whether it is powered. */
  void replaceTileKeepingFlags(int xpos, int ypos, int tileNumber) {
    replaceTile(xpos, ypos, (char) (tileNumber | (map[ypos][xpos] & ALLBITS)));
  }

  private void replaceTile(int xpos, int ypos, char newTile) {
    if (map[ypos][xpos] != newTile) {
      map[ypos][xpos] = newTile;
      mapEvents.tileChanged(xpos, ypos);
    }
  }

  public void setTilePower(int xpos, int ypos, boolean power) {
    map[ypos][xpos] = (char) ((map[ypos][xpos] & ~PWRBIT) | (power ? PWRBIT : 0));
  }

  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && xpos < getWidth() && ypos >= 0 && ypos < getHeight();
  }

  boolean hasPower(int x, int y) {
    return powerGrid.isPowered(x, y);
  }

  /** Checks whether the next call to animate() will collect taxes and process the budget. */
  public boolean isBudgetTime() {
    return clock.isBudgetTime(TaxCollector.TAXFREQ);
  }

  private void step() {
    simulate(clock.step());
    mapEvents.reportOverlayChanges();
  }

  private void clearCensus() {
    counting.clear();
    powerGrid.getPlants().clear();

    for (int y = 0; y < fireStMap.length; y++) {
      for (int x = 0; x < fireStMap[y].length; x++) {
        fireStMap[y][x] = 0;
        policeMap[y][x] = 0;
      }
    }
  }

  private void simulate(int mod16) {
    int band = getWidth() / 8;

    switch (mod16) {
      case 0 -> beginCycle();
      case 1, 2, 3, 4, 5, 6, 7 -> mapScan((mod16 - 1) * band, mod16 * band);
      case 8 -> mapScan(7 * band, getWidth()); // the last band takes the remainder
      case 9 -> collectStatistics();
      case 10 -> decayAndReport();
      case 11 -> {
        powerScan();
        mapEvents.overlaysChanged();
      }
      case 12 -> ptlScan();
      case 13 -> crimeScan();
      case 14 -> popDenScan();
      case 15 -> {
        fireAnalysis();
        randomDisasters.strike();
      }
      default -> throw new IllegalStateException("unreachable");
    }
  }

  private void beginCycle() {
    clock.beginWeek();
    if (clock.getScycle() % 2 == 0) {
      updateDemand();
    }
    clearCensus();
  }

  private void collectStatistics() {
    if (clock.getCityTime() % CENSUSRATE == 0) {
      takeCensus();

      if (clock.getCityTime() % (CENSUSRATE * 12) == 0) {
        takeCensus2();
      }

      cityEvents.censusChanged();
    }

    collectTaxPartial();

    if (clock.getCityTime() % TaxCollector.TAXFREQ == 0) {
      collectTax();
      evaluation.cityEvaluation();
    }
  }

  private void decayAndReport() {
    if (clock.getScycle() % 5 == 0) { // every ~10 weeks
      decROGMem();
    }
    decTrafficMem();
    mapEvents.overlaysChanged();
    advisor.advise(
        new CityCondition(
            clock.getCityTime(), totalPop, pollutionAverage, crimeAverage, trafficAverage));
  }

  private int computePopDen(int x, int y, char tile) {
    if (tile == RESCLR) {
      return doFreePop(x, y);
    }

    if (tile < COMBASE) {
      return residentialZonePop(tile);
    }

    if (tile < INDBASE) {
      return commercialZonePop(tile) * 8;
    }

    if (tile < PORTBASE) {
      return industrialZonePop(tile) * 8;
    }

    return 0;
  }

  public void calculateCenterMass() {
    popDenScan();
    mapEvents.reportOverlayChanges();
  }

  private void popDenScan() {
    int xtot = 0;
    int ytot = 0;
    int zoneCount = 0;
    int width = getWidth();
    int height = getHeight();
    int[][] tem = new int[(height + 1) / 2][(width + 1) / 2];

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        char tile = getTile(x, y);
        if (isZoneCenter(tile)) {
          int den = computePopDen(x, y, tile) * 8;
          if (den > 254) {
            den = 254;
          }
          tem[y / 2][x / 2] = den;
          xtot += x;
          ytot += y;
          zoneCount++;
        }
      }
    }

    tem = doSmooth(tem);
    tem = doSmooth(tem);
    tem = doSmooth(tem);

    for (int x = 0; x < (width + 1) / 2; x++) {
      for (int y = 0; y < (height + 1) / 2; y++) {
        popDensity[y][x] = 2 * tem[y][x];
      }
    }

    distIntMarket(); // set ComRate

    // find center of mass for city
    if (zoneCount == 0) {
      centerMassX = (width + 1) / 2;
      centerMassY = (height + 1) / 2;
    } else {
      centerMassX = xtot / zoneCount;
      centerMassY = ytot / zoneCount;
    }

    mapEvents.overlaysChanged();
  }

  private void distIntMarket() {
    for (int y = 0; y < comRate.length; y++) {
      for (int x = 0; x < comRate[y].length; x++) {
        int z = getDisCC(x * 4, y * 4);
        z /= 4;
        z = 64 - z;
        comRate[y][x] = z;
      }
    }
  }

  // tends to empty RateOGMem[][]
  private void decROGMem() {
    for (int y = 0; y < rateOGMem.length; y++) {
      for (int x = 0; x < rateOGMem[y].length; x++) {
        int z = rateOGMem[y][x];
        if (z == 0) {
          continue;
        }

        if (z > 0) {
          rateOGMem[y][x]--;
          if (z > 200) {
            rateOGMem[y][x] = 200; // prevent overflow?
          }
          continue;
        }

        rateOGMem[y][x]++;
        if (z < -200) {
          rateOGMem[y][x] = -200;
        }
      }
    }
  }

  // tends to empty trfDensity
  private void decTrafficMem() {
    for (int y = 0; y < trfDensity.length; y++) {
      for (int x = 0; x < trfDensity[y].length; x++) {
        int z = trfDensity[y][x];
        if (z != 0) {
          if (z > 200) {
            trfDensity[y][x] = z - 34;
          } else if (z > 24) {
            trfDensity[y][x] = z - 24;
          } else {
            trfDensity[y][x] = 0;
          }
        }
      }
    }
  }

  private void crimeScan() {
    policeMap = smoothFirePoliceMap(policeMap);
    policeMap = smoothFirePoliceMap(policeMap);
    policeMap = smoothFirePoliceMap(policeMap);

    for (int sy = 0; sy < policeMap.length; sy++) {
      System.arraycopy(policeMap[sy], 0, policeMapEffect[sy], 0, policeMap[sy].length);
    }

    int count = 0;
    int sum = 0;
    int cmax = 0;
    for (int hy = 0; hy < landValueMem.length; hy++) {
      for (int hx = 0; hx < landValueMem[hy].length; hx++) {
        int val = landValueMem[hy][hx];
        if (val == 0) {
          crimeMem[hy][hx] = 0;
        } else {
          count++;
          int z = 128 - val + popDensity[hy][hx];
          z = Math.min(300, z);
          z -= policeMap[hy / 4][hx / 4];
          z = Math.min(250, z);
          z = Math.max(0, z);
          crimeMem[hy][hx] = z;

          sum += z;
          if (z > cmax || (z == cmax && random.nextInt(4) == 0)) {
            cmax = z;
          }
        }
      }
    }

    crimeAverage = count == 0 ? 0 : sum / count;

    mapEvents.overlaysChanged();
  }

  private void fireAnalysis() {
    fireStMap = smoothFirePoliceMap(fireStMap);
    fireStMap = smoothFirePoliceMap(fireStMap);
    fireStMap = smoothFirePoliceMap(fireStMap);
    for (int sy = 0; sy < fireStMap.length; sy++) {
      System.arraycopy(fireStMap[sy], 0, fireRate[sy], 0, fireStMap[sy].length);
    }

    mapEvents.overlaysChanged();
  }

  private void powerScan() {
    if (!powerGrid.distribute(
        counting.get(CensusCounter.COAL_PLANT) * 700
            + counting.get(CensusCounter.NUCLEAR_PLANT) * 2000)) {
      // trigger notification
      cityEvents.cityMessage(MicropolisMessage.BROWNOUTS_REPORT, null);
    }
  }

  /** Increase the traffic-density measurement at a particular spot. */
  void addTraffic(int mapX, int mapY) {
    int z = trfDensity[mapY / 2][mapX / 2];
    z += 50;

    // FIXME- why is this only capped to 240
    // by random chance. why is there no cap
    // the rest of the time?

    if (z > 240 && random.nextInt(6) == 0) {
      z = 240;

      HelicopterSprite copter = (HelicopterSprite) getSprite(SpriteKind.COP);
      if (copter != null) {
        copter.setDestX(mapX);
        copter.setDestY(mapY);
      }
    }

    trfDensity[mapY / 2][mapX / 2] = z;
  }

  /** Accessor method for fireRate[]. */
  int getFireStationCoverage(int xpos, int ypos) {
    return fireRate[ypos / 8][xpos / 8];
  }

  /** Accessor method for landValueMem overlay. */
  public int getLandValue(int xpos, int ypos) {
    return testBounds(xpos, ypos) ? landValueMem[ypos / 2][xpos / 2] : 0;
  }

  public int getTrafficDensity(int xpos, int ypos) {
    return testBounds(xpos, ypos) ? trfDensity[ypos / 2][xpos / 2] : 0;
  }

  // power, terrain, land value
  private void ptlScan() {
    int qX = (getWidth() + 3) / 4;
    int qY = (getHeight() + 3) / 4;
    int[][] qtem = new int[qY][qX];

    int landValueTotal = 0;
    int landValueCount = 0;

    int hwldx = (getWidth() + 1) / 2;
    int hwldy = (getHeight() + 1) / 2;
    int[][] tem = new int[hwldy][hwldx];
    for (int x = 0; x < hwldx; x++) {
      for (int y = 0; y < hwldy; y++) {
        int plevel = 0;
        int lvflag = 0;
        int zx = 2 * x;
        int zy = 2 * y;

        for (int mx = zx; mx <= zx + 1; mx++) {
          for (int my = zy; my <= zy + 1; my++) {
            int tile = getTile(mx, my);
            if (tile != DIRT) {
              if (tile < RUBBLE) // natural land features
              {
                // inc terrainMem
                qtem[y / 2][x / 2] += 15;
                continue;
              }
              plevel += getPollutionValue(tile);
              if (isConstructed(tile)) {
                lvflag++;
              }
            }
          }
        }

        if (plevel < 0) {
          plevel = 250;
        } // ?

        if (plevel > 255) {
          plevel = 255;
        }

        tem[y][x] = plevel;

        if (lvflag == 0) {
          landValueMem[y][x] = 0;
        } else {
          // land value equation

          int dis = 34 - getDisCC(x, y);
          dis *= 4;
          dis += terrainMem[y / 2][x / 2];
          dis -= pollutionMem[y][x];
          if (crimeMem[y][x] > 190) {
            dis -= 20;
          }
          if (dis > 250) {
            dis = 250;
          }
          if (dis < 1) {
            dis = 1;
          }
          landValueMem[y][x] = dis;
          landValueTotal += dis;
          landValueCount++;
        }
      }
    }

    landValueAverage = landValueCount == 0 ? 0 : landValueTotal / landValueCount;

    tem = doSmooth(tem);
    tem = doSmooth(tem);

    int pcount = 0;
    int ptotal = 0;
    int pmax = 0;
    for (int x = 0; x < hwldx; x++) {
      for (int y = 0; y < hwldy; y++) {
        int z = tem[y][x];
        pollutionMem[y][x] = z;

        if (z != 0) {
          pcount++;
          ptotal += z;

          if (z > pmax || (z == pmax && random.nextInt(4) == 0)) {
            pmax = z;
            pollutionMaxLocationX = 2 * x;
            pollutionMaxLocationY = 2 * y;
          }
        }
      }
    }

    pollutionAverage = pcount == 0 ? 0 : ptotal / pcount;

    terrainMem = smoothTerrain(qtem);

    mapEvents.overlaysChanged();
  }

  CityLocation getLocationOfMaxPollution() {
    return new CityLocation(pollutionMaxLocationX, pollutionMaxLocationY);
  }

  private void updateDemand() {
    totalPop = Demand.totalPopulation(counting);
    valves.update(counting, history, budget.getTaxEffect(), options.gameLevel());
    cityEvents.demandChanged();
  }

  public int getCityPopulation() {
    return advisor.getCityPopulation();
  }

  // calculate manhatten distance (in 2-units) from center of city
  // capped at 32
  private int getDisCC(int x, int y) {
    assert x >= 0 && x <= getWidth() / 2;
    assert y >= 0 && y <= getHeight() / 2;

    int xdis = Math.abs(x - centerMassX / 2);
    int ydis = Math.abs(y - centerMassY / 2);

    int z = xdis + ydis;
    return Math.min(z, 32);
  }

  private void initTileBehaviors() {
    Map<String, TileBehavior> bb;
    bb = new HashMap<>();

    bb.put("FIRE", new TerrainBehavior(this, TerrainKind.FIRE));
    bb.put("FLOOD", new TerrainBehavior(this, TerrainKind.FLOOD));
    bb.put("RADIOACTIVE", new TerrainBehavior(this, TerrainKind.RADIOACTIVE));
    bb.put("ROAD", new TerrainBehavior(this, TerrainKind.ROAD));
    bb.put("RAIL", new TerrainBehavior(this, TerrainKind.RAIL));
    bb.put("EXPLOSION", new TerrainBehavior(this, TerrainKind.EXPLOSION));
    bb.put("RESIDENTIAL", new ResidentialZone(this));
    bb.put("HOSPITAL_CHURCH", new HospitalChurch(this));
    bb.put("COMMERCIAL", new CommercialZone(this));
    bb.put("INDUSTRIAL", new IndustrialZone(this));
    bb.put("COAL", new PowerPlant(this));
    bb.put("NUCLEAR", new NuclearPowerPlant(this));
    bb.put("FIRESTATION", new FireStation(this));
    bb.put("POLICESTATION", new PoliceStation(this));
    bb.put("STADIUM_EMPTY", new EmptyStadium(this));
    bb.put("STADIUM_FULL", new FullStadium(this));
    bb.put("AIRPORT", new Airport(this));
    bb.put("SEAPORT", new Seaport(this));

    tileBehaviors = bb;
  }

  private void mapScan(int x0, int x1) {
    for (int x = x0; x < x1; x++) {
      for (int y = 0; y < getHeight(); y++) {
        mapScanTile(x, y);
      }
    }
  }

  private void mapScanTile(int xpos, int ypos) {
    int tile = getTile(xpos, ypos);
    String behaviorStr = getTileBehavior(tile);
    if (behaviorStr == null) {
      return; // nothing to do
    }

    TileBehavior b = tileBehaviors.get(behaviorStr);
    if (b != null) {
      b.processTile(xpos, ypos);
    } else {
      throw new IllegalStateException("Unknown behavior: " + behaviorStr);
    }
  }

  void generateShip() {
    spriteSpawner.generateShip();
  }

  @Nullable Sprite getSprite(SpriteKind kind) {
    return sprites.find(kind);
  }

  boolean hasSprite(SpriteKind kind) {
    return sprites.has(kind);
  }

  void generateCopter(int xpos, int ypos) {
    spriteSpawner.generateCopter(xpos, ypos);
  }

  void generatePlane(int xpos, int ypos) {
    spriteSpawner.generatePlane(xpos, ypos);
  }

  void generateTrain(int xpos, int ypos) {
    spriteSpawner.generateTrain(xpos, ypos);
  }

  int doFreePop(int xpos, int ypos) {
    return zones.countHouses(xpos, ypos);
  }

  // called every several cycles; this takes the census data collected in this
  // cycle and records it to the history
  //
  private void takeCensus() {
    int resMax = 0;
    int comMax = 0;
    int indMax = 0;

    for (int i = 118; i >= 0; i--) {
      if (history.getRes()[i] > resMax) {
        resMax = history.getRes()[i];
      }
      if (history.getCom()[i] > comMax) {
        comMax = history.getRes()[i];
      }
      if (history.getInd()[i] > indMax) {
        indMax = history.getInd()[i];
      }

      history.getRes()[i + 1] = history.getRes()[i];
      history.getCom()[i + 1] = history.getCom()[i];
      history.getInd()[i + 1] = history.getInd()[i];
      history.getCrime()[i + 1] = history.getCrime()[i];
      history.getPollution()[i + 1] = history.getPollution()[i];
      history.getMoney()[i + 1] = history.getMoney()[i];
    }

    history.getRes()[0] = counting.get(CensusCounter.RESIDENTIAL_POPULATION) / 8;
    history.getCom()[0] = counting.get(CensusCounter.COMMERCIAL_POPULATION);
    history.getInd()[0] = counting.get(CensusCounter.INDUSTRIAL_POPULATION);

    crimeRamp += (crimeAverage - crimeRamp) / 4;
    history.getCrime()[0] = Math.min(255, crimeRamp);

    polluteRamp += (pollutionAverage - polluteRamp) / 4;
    history.getPollution()[0] = Math.min(255, polluteRamp);

    int moneyScaled = budget.getCashFlow() / 20 + 128;
    if (moneyScaled < 0) {
      moneyScaled = 0;
    }
    if (moneyScaled > 255) {
      moneyScaled = 255;
    }
    history.getMoney()[0] = moneyScaled;

    history.setCityTime(clock.getCityTime());

    counting.assessNeeds();
  }

  private void takeCensus2() {
    // update long term graphs
    int resMax = 0;
    int comMax = 0;
    int indMax = 0;

    for (int i = 238; i >= 120; i--) {
      if (history.getRes()[i] > resMax) {
        resMax = history.getRes()[i];
      }
      if (history.getCom()[i] > comMax) {
        comMax = history.getRes()[i];
      }
      if (history.getInd()[i] > indMax) {
        indMax = history.getInd()[i];
      }

      history.getRes()[i + 1] = history.getRes()[i];
      history.getCom()[i + 1] = history.getCom()[i];
      history.getInd()[i + 1] = history.getInd()[i];
      history.getCrime()[i + 1] = history.getCrime()[i];
      history.getPollution()[i + 1] = history.getPollution()[i];
      history.getMoney()[i + 1] = history.getMoney()[i];
    }

    history.getRes()[120] = counting.get(CensusCounter.RESIDENTIAL_POPULATION) / 8;
    history.getCom()[120] = counting.get(CensusCounter.COMMERCIAL_POPULATION);
    history.getInd()[120] = counting.get(CensusCounter.INDUSTRIAL_POPULATION);
    history.getCrime()[120] = history.getCrime()[0];
    history.getPollution()[120] = history.getPollution()[0];
    history.getMoney()[120] = history.getMoney()[0];
  }

  private void collectTaxPartial() {
    counting.rememberForBudget(totalPop);

    taxCollector.collectPartial(generateBudget());
  }

  private void collectTax() {
    financialHistory.add(0, taxCollector.collect(clock.getCityTime()));
    cityEvents.fundsChanged();
  }

  /** Calculate the current budget numbers. */
  public BudgetNumbers generateBudget() {
    BudgetCensus counted = counting.getBudgetCensus();
    return BudgetCalculation.calculate(
        new BudgetBasis(
            budget.getCityTax(),
            budget.getRoadPercent(),
            budget.getFirePercent(),
            budget.getPolicePercent(),
            counted.totalPop(),
            landValueAverage,
            options.gameLevel(),
            counted.roadTotal(),
            counted.railTotal(),
            counted.fireStationCount(),
            counted.policeCount(),
            budget.getTotalFunds()));
  }

  int getPopulationDensity(int xpos, int ypos) {
    return popDensity[ypos / 2][xpos / 2];
  }

  void doMeltdown(int xpos, int ypos) {
    disasters.meltdownAt(xpos, ypos);
  }

  /** City files are untrusted, so replace values the simulation can never produce. */
  private void sanitizeLoadedValues() {
    clock.setCityTime(Math.max(0, clock.getCityTime()));
    if (evaluation.getCityClass() < 0 || evaluation.getCityClass() > 5) {
      evaluation.setCityClass(0);
    }
    if (evaluation.getCityScore() < 1 || evaluation.getCityScore() > 999) {
      evaluation.setCityScore(500);
    }

    crimeRamp = Math.max(0, crimeRamp);
    polluteRamp = Math.max(0, polluteRamp);
    landValueAverage = Math.max(0, landValueAverage);
    crimeAverage = Math.max(0, crimeAverage);
    pollutionAverage = Math.max(0, pollutionAverage);
    budget.sanitizeLoaded();
  }

  private void apply(CityRecord city) {
    counting.restore(CensusCounter.RESIDENTIAL_POPULATION, city.resPop());
    counting.restore(CensusCounter.COMMERCIAL_POPULATION, city.comPop());
    counting.restore(CensusCounter.INDUSTRIAL_POPULATION, city.indPop());
    valves.restore(city.resValve(), city.comValve(), city.indValve());
    clock.setCityTime(city.cityTime());
    crimeRamp = city.crimeRamp();
    polluteRamp = city.polluteRamp();
    landValueAverage = city.landValueAverage();
    crimeAverage = city.crimeAverage();
    pollutionAverage = city.pollutionAverage();
    evaluation.setCityClass(city.cityClass());
    evaluation.setCityScore(city.cityScore());
    budget.setTotalFunds(city.totalFunds());
    options = options.restoredFrom(city);
    budget.setCityTax(city.cityTax());
    budget.setPolicePercent(city.policePercent());
    budget.setFirePercent(city.firePercent());
    budget.setRoadPercent(city.roadPercent());

    sanitizeLoadedValues();
  }

  private CityRecord toRecord() {
    return new CityRecord(
        counting.get(CensusCounter.RESIDENTIAL_POPULATION),
        counting.get(CensusCounter.COMMERCIAL_POPULATION),
        counting.get(CensusCounter.INDUSTRIAL_POPULATION),
        valves.getResValve(),
        valves.getComValve(),
        valves.getIndValve(),
        clock.getCityTime(),
        crimeRamp,
        polluteRamp,
        landValueAverage,
        crimeAverage,
        pollutionAverage,
        options.gameLevel(),
        evaluation.getCityClass(),
        evaluation.getCityScore(),
        budget.getTotalFunds(),
        options.autoBulldoze(),
        options.autoBudget(),
        options.autoGo(),
        budget.getCityTax(),
        options.simSpeed(),
        budget.getPolicePercent(),
        budget.getFirePercent(),
        budget.getRoadPercent());
  }

  /**
   * Replaces this city with the one stored in a file.
   *
   * @throws CityFileFormatException if the file is not a city file
   * @throws IOException if the file cannot be read
   */
  public void load(File filename) throws IOException {
    byte[] city = CityFileBytes.read(filename.toPath());
    load(new DataInputStream(new ByteArrayInputStream(city)));
  }

  private void checkPowerMap() {
    counting.clear(CensusCounter.COAL_PLANT);
    counting.clear(CensusCounter.NUCLEAR_PLANT);

    powerGrid.getPlants().clear();
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        int tile = getTile(x, y);
        if (tile == NUCLEAR) {
          counting.count(CensusCounter.NUCLEAR_PLANT);
          powerGrid.getPlants().add(new CityLocation(x, y));
        } else if (tile == POWERPLANT) {
          counting.count(CensusCounter.COAL_PLANT);
          powerGrid.getPlants().add(new CityLocation(x, y));
        }
      }
    }

    powerScan();
  }

  private void load(DataInput dis) throws IOException {
    CityFileCodec.readHistory(history, dis);
    apply(CityFileCodec.readRecord(dis));
    CityFileCodec.readMap(map, dis);
    MapSanitizer.sanitize(map);

    checkPowerMap();

    fireWholeMapChanged();
    cityEvents.demandChanged();
    cityEvents.fundsChanged();
  }

  /** Saves the city; a failure leaves an existing file as it was. */
  public void save(File filename) throws IOException {
    AtomicFile.write(filename.toPath(), this::save);
  }

  /** The city as it is written to a file. */
  public byte[] toBytes() {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try {
      save(bytes);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the city to memory", e);
    }
    return bytes.toByteArray();
  }

  private void save(OutputStream out) throws IOException {
    DataOutputStream data = new DataOutputStream(out);
    save((DataOutput) data);
    data.flush();
  }

  private void save(DataOutput out) throws IOException {
    CityFileCodec.writeHistory(history, out);
    CityFileCodec.writeRecord(toRecord(), out);
    CityFileCodec.writeMap(map, this::isTileDozeable, out);
  }

  public int getCityTime() {
    return clock.getCityTime();
  }

  public int getAcycle() {
    return clock.getAcycle();
  }

  public void toggleAutoBudget() {
    options = options.withAutoBudget(!options.autoBudget());
    cityEvents.optionsChanged();
  }

  public void toggleAutoBulldoze() {
    options = options.withAutoBulldoze(!options.autoBulldoze());
    cityEvents.optionsChanged();
  }

  public void toggleDisasters() {
    options = options.withNoDisasters(!options.noDisasters());
    cityEvents.optionsChanged();
  }

  public void setSpeed(Speed newSpeed) {
    options = options.withSimSpeed(newSpeed);
    cityEvents.optionsChanged();
  }

  public void animate() {
    if (clock.animate()) {
      step();
    }
    sprites.moveAll();
    animateTiles();
  }

  public Sprite[] allSprites() {
    return sprites.toArray();
  }

  void addSprite(Sprite sprite) {
    sprites.add(sprite);
  }

  private void animateTiles() {
    for (int y = 0; y < map.length; y++) {
      for (int x = 0; x < map[y].length; x++) {
        char tilevalue = map[y][x];
        TileSpec spec = Tiles.get(tilevalue & LOMASK);
        TileSpec next = spec != null ? spec.getAnimNext() : null;
        if (next != null) {
          replaceTileKeepingFlags(x, y, next.getTileNumber());
        }
      }
    }
  }

  public void makeSound(int x, int y, Sound sound) {
    cityEvents.citySound(sound, new CityLocation(x, y));
  }

  public void makeEarthquake() {
    disasters.earthquake();
  }

  public void makeFire() {
    disasters.fire();
  }

  /**
   * Force a meltdown to occur.
   *
   * @return true if a metldown was initiated.
   */
  public boolean makeMeltdown() {
    return disasters.meltdown();
  }

  public void makeMonster() {
    disasters.monster();
  }

  public void makeTornado() {
    disasters.tornado();
  }

  public void makeFlood() {
    disasters.flood();
  }

  /** The number of turns the current flood will last. */
  int getFloodCnt() {
    return disasters.getFloodCnt();
  }

  void killZone(int xpos, int ypos, int zoneTile) {
    zones.kill(xpos, ypos, zoneTile);
  }

  void powerZone(int xpos, int ypos, CityDimension zoneSize) {
    zones.power(xpos, ypos, zoneSize);
  }

  void shutdownZone(int xpos, int ypos, CityDimension zoneSize) {
    zones.shutdown(xpos, ypos, zoneSize);
  }

  void makeExplosion(int xpos, int ypos) {
    spriteSpawner.explode(xpos, ypos);
  }

  /** Uses x,y coordinates as 1/16th-length tiles. */
  void makeExplosionAt(int x, int y) {
    spriteSpawner.explodeAt(x, y);
  }

  void sendMessageAt(MicropolisMessage message, int x, int y) {
    cityEvents.cityMessage(message, new CityLocation(x, y));
  }

  public ZoneStatus queryZoneStatus(int xpos, int ypos) {
    ZoneStatus zs = new ZoneStatus();
    zs.setBuilding(getDescriptionNumber(getTile(xpos, ypos)));

    int z;
    z = popDensity[ypos / 2][xpos / 2] / 64 % 4;
    zs.setPopDensity(z + 1);

    z = landValueMem[ypos / 2][xpos / 2];
    z = z < 30 ? 4 : z < 80 ? 5 : z < 150 ? 6 : 7;
    zs.setLandValue(z + 1);

    z = crimeMem[ypos / 2][xpos / 2] / 64 % 4 + 8;
    zs.setCrimeLevel(z + 1);

    z = Math.max(13, pollutionMem[ypos / 2][xpos / 2] / 64 % 4 + 12);
    zs.setPollution(z + 1);

    z = rateOGMem[ypos / 8][xpos / 8];
    z = z < 0 ? 16 : z == 0 ? 17 : z <= 100 ? 18 : 19;
    zs.setGrowthRate(z + 1);

    return zs;
  }

  public void setGameLevel(int newLevel) {
    options = options.withGameLevel(newLevel);
    cityEvents.optionsChanged();
  }

  public void setFunds(int totalFunds) {
    budget.setTotalFunds(totalFunds);
  }

  Iterable<Sprite> getSprites() {
    return sprites.view();
  }

  List<CityLocation> getPowerPlants() {
    return powerGrid.getPlants();
  }
}
