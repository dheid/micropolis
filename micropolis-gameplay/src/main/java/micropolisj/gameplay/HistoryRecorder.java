// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay;

import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.building.LoadedBudgetCensus;
import micropolisj.gameplay.census.Advisor;
import micropolisj.gameplay.census.Census;
import micropolisj.gameplay.census.Demand;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.statistics.History;
import micropolisj.gameplay.view.PowerSupply;

/** Writes the census of a city into its history, which the graphs show. */
final class HistoryRecorder {

  /** The short-term graphs take the first 120 entries of each history, the long-term the rest. */
  private static final int LONG_TERM_START = 120;

  private static final int LAST_ENTRY = 239;

  /** History values are bytes, as in the original. */
  private static final int MAX_VALUE = 255;

  /** The residents are counted in units of eight, so that they fit into a byte. */
  private static final int RESIDENTS_PER_UNIT = 8;

  /** How slowly crime and pollution in the history follow their averages. */
  private static final int RAMP_INERTIA = 4;

  /** Scales the cash flow into a byte around the middle value. */
  private static final int CASH_FLOW_SCALE = 20;

  private static final int NO_CASH_FLOW = 128;

  private final History history;
  private final Census census;
  private final CityBudget budget;
  private final OverlayScans scans;
  private final SimulationClock clock;
  private final CityMap map;
  private final PowerSupply power;

  /** Crime and pollution as the history shows them, following the averages slowly. */
  @Getter(AccessLevel.PACKAGE)
  private int crimeRamp;

  @Getter(AccessLevel.PACKAGE)
  private int polluteRamp;

  HistoryRecorder(CityParts parts) {
    history = parts.getHistory();
    census = parts.getCensus();
    budget = parts.getFinances().getBudget();
    scans = parts.getScans();
    clock = parts.getClock();
    map = parts.getMap();
    power = parts.getPowerGrid();
  }

  /** Records the census collected in this cycle in the short-term history. */
  void recordShortTerm() {
    shift(0, LONG_TERM_START - 1);
    history.getRes()[0] = census.get(CensusCounter.RESIDENTIAL_POPULATION) / RESIDENTS_PER_UNIT;
    history.getCom()[0] = census.get(CensusCounter.COMMERCIAL_POPULATION);
    history.getInd()[0] = census.get(CensusCounter.INDUSTRIAL_POPULATION);

    crimeRamp += (scans.getCrimeAverage() - crimeRamp) / RAMP_INERTIA;
    history.getCrime()[0] = Math.min(MAX_VALUE, crimeRamp);

    polluteRamp += (scans.getPollutionAverage() - polluteRamp) / RAMP_INERTIA;
    history.getPollution()[0] = Math.min(MAX_VALUE, polluteRamp);

    // no ramp: the average of the whole map is smooth, and a ramp would hide a relief for months
    history.getTraffic()[0] = Math.min(MAX_VALUE, scans.measureTrafficAverage());

    history.getPower()[0] = power.getPowerUsePercent();

    history.getMoney()[0] =
        Math.clamp(budget.getCashFlow() / CASH_FLOW_SCALE + NO_CASH_FLOW, 0, MAX_VALUE);
    history.setCityTime(clock.getCityTime());

    census.assessNeeds();
  }

  /** Records the census and the latest short-term values in the long-term history. */
  void recordLongTerm() {
    shift(LONG_TERM_START, LAST_ENTRY);
    history.getRes()[LONG_TERM_START] =
        census.get(CensusCounter.RESIDENTIAL_POPULATION) / RESIDENTS_PER_UNIT;
    history.getCom()[LONG_TERM_START] = census.get(CensusCounter.COMMERCIAL_POPULATION);
    history.getInd()[LONG_TERM_START] = census.get(CensusCounter.INDUSTRIAL_POPULATION);
    history.getCrime()[LONG_TERM_START] = history.getCrime()[0];
    history.getPollution()[LONG_TERM_START] = history.getPollution()[0];
    history.getTraffic()[LONG_TERM_START] = history.getTraffic()[0];
    history.getPower()[LONG_TERM_START] = history.getPower()[0];
    history.getMoney()[LONG_TERM_START] = history.getMoney()[0];
  }

  /** Takes over the ramps of a city file. */
  void restore(int crimeRamp, int polluteRamp) {
    this.crimeRamp = crimeRamp;
    this.polluteRamp = polluteRamp;
  }

  /** Moves the entries from {@code first} on one place back; the one at {@code last} drops out. */
  private void shift(int first, int last) {
    for (int i = last - 1; i >= first; i--) {
      history.getRes()[i + 1] = history.getRes()[i];
      history.getCom()[i + 1] = history.getCom()[i];
      history.getInd()[i + 1] = history.getInd()[i];
      history.getCrime()[i + 1] = history.getCrime()[i];
      history.getPollution()[i + 1] = history.getPollution()[i];
      history.getTraffic()[i + 1] = history.getTraffic()[i];
      history.getPower()[i + 1] = history.getPower()[i];
      history.getMoney()[i + 1] = history.getMoney()[i];
    }
  }

  /**
   * Tells the advisor and the budget the population of a loaded city, so that it is known before
   * the first step. A file saved during a map scan holds only a part of the zone populations, so
   * the latest values of the history count where they are higher. A map without zones has no
   * inhabitants, whatever its file says, as with some of the sample maps.
   */
  void restorePopulation(Advisor advisor) {
    if (!hasZones()) {
      advisor.restorePopulation(0, 0, 0);
      census.setBudgetCensus(LoadedBudgetCensus.count(map, 0));
      return;
    }
    int residents =
        Math.max(
            census.get(CensusCounter.RESIDENTIAL_POPULATION),
            history.getRes()[0] * RESIDENTS_PER_UNIT);
    int commerce = Math.max(census.get(CensusCounter.COMMERCIAL_POPULATION), history.getCom()[0]);
    int industry = Math.max(census.get(CensusCounter.INDUSTRIAL_POPULATION), history.getInd()[0]);
    advisor.restorePopulation(residents, commerce, industry);
    census.setBudgetCensus(
        LoadedBudgetCensus.count(map, Demand.countPopulation(residents, commerce, industry)));
  }

  private boolean hasZones() {
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        if (TileConstants.isZoneCenter(map.getTile(x, y))) {
          return true;
        }
      }
    }
    return false;
  }
}
