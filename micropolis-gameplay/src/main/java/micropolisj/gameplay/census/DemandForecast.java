// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.census;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.statistics.History;

/**
 * The population the job and housing market would support, each as a ratio to the present one. For
 * commerce and industry without any population it is the projected population itself.
 */
record DemandForecast(double residential, double commercial, double industrial) {

  /** What each port adds to the projected demand of its kind: five percent. */
  private static final double TRADE_PER_PORT = 0.05;

  /** More ports than this add nothing, so that ports help but cannot replace residents. */
  private static final int MAX_TRADING_PORTS = 4;

  static DemandForecast forecast(
      CensusView census, History history, int gameLevel, PortTrade trade) {
    double residents = normalizedResidents(census.get(CensusCounter.RESIDENTIAL_POPULATION));
    int commerce = census.get(CensusCounter.COMMERCIAL_POPULATION);
    int industry = census.get(CensusCounter.INDUSTRIAL_POPULATION);
    double laborBase = laborBase(history);

    double internalMarket = (residents + commerce + industry) / 3.7;
    double projectedCommerce = internalMarket * laborBase * tradeFactor(trade.airports());
    double projectedIndustry =
        Math.max(5.0, industry * laborBase * GameLevel.getIndustryGrowthFactor(gameLevel))
            * tradeFactor(trade.seaports());

    return new DemandForecast(
        residentialRatio(residents, history),
        ratio(projectedCommerce, commerce),
        ratio(projectedIndustry, industry));
  }

  private static double tradeFactor(int ports) {
    return 1 + TRADE_PER_PORT * Math.min(ports, MAX_TRADING_PORTS);
  }

  /**
   * A house counts an eighth of what a commercial or industrial zone counts per person. Whole
   * numbers as in the original, so fewer than eight residents count as none.
   */
  static int normalizedResidents(int residents) {
    return residents / 8;
  }

  private static double residentialRatio(double residents, History history) {
    if (residents == 0) {
      return 1.3;
    }
    double employment = (history.getCom()[1] + history.getInd()[1]) / residents;
    double migration = residents * (employment - 1);
    double births = residents * 0.02;
    return (residents + migration + births) / residents;
  }

  /** The jobs per resident of the last census, between 0.0 and 1.3. */
  private static double laborBase(History history) {
    double jobs = history.getCom()[1] + history.getInd()[1];
    double laborBase = jobs == 0.0 ? 1 : history.getRes()[1] / jobs;
    return Math.clamp(laborBase, 0.0, 1.3);
  }

  private static double ratio(double projected, int present) {
    return present == 0 ? projected : projected / present;
  }
}
