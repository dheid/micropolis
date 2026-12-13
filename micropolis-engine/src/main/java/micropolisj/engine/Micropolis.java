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
import static micropolisj.engine.map.TileConstants.LOMASK;
import static micropolisj.engine.map.TileConstants.NUCLEAR;
import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static micropolisj.engine.map.TileConstants.PWRBIT;
import static micropolisj.engine.map.TileConstants.getDescriptionNumber;
import static micropolisj.engine.map.TileConstants.getTileBehavior;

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

  // full size arrays
  @Getter private final char[][] map;

  @Getter private final CityOverlays overlays;
  private final PopulationDensityScan populationScan;
  private final PollutionLandValueScan landScan;
  private final CrimeScan crimes;
  private final TrafficMap traffic;
  private final GrowthRateMap growthRate;

  @Getter(AccessLevel.PACKAGE)
  private final StationCoverage fireCoverage;

  @Getter(AccessLevel.PACKAGE)
  private final StationCoverage policeCoverage;

  /** The center of mass of the city, in tiles. */
  @Getter private int centerMassX;

  @Getter private int centerMassY;

  @Getter private int totalPop;
  @Getter private int crimeAverage;
  @Getter private int pollutionAverage;
  @Getter private int landValueAverage;
  @Getter private int trafficAverage;
  private final Disasters disasters;
  private final RandomDisasters randomDisasters;
  private final PowerGrid powerGrid;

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
    map = new char[DEFAULT_HEIGHT][DEFAULT_WIDTH];
    powerGrid = new PowerGrid(this, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    populationScan = new PopulationDensityScan(this);
    landScan = new PollutionLandValueScan(this, populationScan);
    crimes = new CrimeScan(DEFAULT_WIDTH, DEFAULT_HEIGHT, random);
    traffic = new TrafficMap(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    growthRate = new GrowthRateMap(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    centerMassX = populationScan.getCenterX();
    centerMassY = populationScan.getCenterY();
    fireCoverage = new StationCoverage(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    policeCoverage = new StationCoverage(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    overlays =
        new CityOverlays(
            landScan.getPollution(),
            crimes.getCrime(),
            populationScan.getDensity(),
            growthRate.getRates(),
            fireCoverage.getCoverage(),
            policeCoverage.getCoverage());
    initTileBehaviors();
  }

  public void spend(int amount) {
    budget.setTotalFunds(budget.getTotalFunds() - amount);
    cityEvents.fundsChanged();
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
    fireCoverage.clearStations();
    policeCoverage.clearStations();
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
      case 12 -> scanLand();
      case 13 -> scanCrime();
      case 14 -> scanPopulationDensity();
      case 15 -> {
        analyzeFireCoverage();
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
      if (totalPop != 0) { // the evaluation of an empty city keeps the last value
        trafficAverage = traffic.average(landScan.getLandValue(), getWidth(), getHeight());
      }
      evaluation.cityEvaluation();
    }
  }

  private void decayAndReport() {
    if (clock.getScycle() % 5 == 0) { // every ~10 weeks
      growthRate.decay();
    }
    traffic.decay();
    mapEvents.overlaysChanged();
    advisor.advise(
        new CityCondition(
            clock.getCityTime(), totalPop, pollutionAverage, crimeAverage, trafficAverage));
  }

  public void calculateCenterMass() {
    scanPopulationDensity();
    mapEvents.reportOverlayChanges();
  }

  private void scanPopulationDensity() {
    populationScan.scan();
    centerMassX = populationScan.getCenterX();
    centerMassY = populationScan.getCenterY();
    mapEvents.overlaysChanged();
  }

  private void scanCrime() {
    policeCoverage.spread();
    crimeAverage =
        crimes.scan(
            landScan.getLandValue(), populationScan.getDensity(), policeCoverage.getCoverage());
    mapEvents.overlaysChanged();
  }

  private void analyzeFireCoverage() {
    fireCoverage.spread();
    mapEvents.overlaysChanged();
  }

  // pollution, terrain, land value
  private void scanLand() {
    landScan.scan(crimes.getCrime());
    pollutionAverage = landScan.getPollutionAverage();
    landValueAverage = landScan.getLandValueAverage();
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
    if (traffic.addTrip(mapX, mapY, random)) {
      HelicopterSprite copter = (HelicopterSprite) getSprite(SpriteKind.COP);
      if (copter != null) {
        copter.setDestX(mapX);
        copter.setDestY(mapY);
      }
    }
  }

  int getFireStationCoverage(int xpos, int ypos) {
    return fireCoverage.getCoverage().valueAt(xpos, ypos);
  }

  public int getLandValue(int xpos, int ypos) {
    return testBounds(xpos, ypos) ? landScan.getLandValue().valueAt(xpos, ypos) : 0;
  }

  public int getTrafficDensity(int xpos, int ypos) {
    return testBounds(xpos, ypos) ? traffic.getDensity().valueAt(xpos, ypos) : 0;
  }

  void recordGrowth(int xpos, int ypos, int amount) {
    growthRate.add(xpos, ypos, amount);
  }

  int getCommercialRate(int xpos, int ypos) {
    return populationScan.getCommercialRate().valueAt(xpos, ypos);
  }

  CityLocation getLocationOfMaxPollution() {
    return landScan.locationOfMaxPollution();
  }

  private void updateDemand() {
    totalPop = Demand.totalPopulation(counting);
    valves.update(counting, history, budget.getTaxEffect(), options.gameLevel());
    cityEvents.demandChanged();
  }

  public int getCityPopulation() {
    return advisor.getCityPopulation();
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
    return populationScan.getDensity().valueAt(xpos, ypos);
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
    z = getPopulationDensity(xpos, ypos) / 64 % 4;
    zs.setPopDensity(z + 1);

    z = landScan.getLandValue().valueAt(xpos, ypos);
    z = z < 30 ? 4 : z < 80 ? 5 : z < 150 ? 6 : 7;
    zs.setLandValue(z + 1);

    z = overlays.crime().valueAt(xpos, ypos) / 64 % 4 + 8;
    zs.setCrimeLevel(z + 1);

    z = Math.max(13, overlays.pollution().valueAt(xpos, ypos) / 64 % 4 + 12);
    zs.setPollution(z + 1);

    z = overlays.growthRate().valueAt(xpos, ypos);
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
