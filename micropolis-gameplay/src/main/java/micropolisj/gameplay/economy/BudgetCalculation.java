// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.economy;

/** Calculates what the city takes in and needs, and what of that it can pay. */
public final class BudgetCalculation {
  /** Road/rail maintenance cost multiplier, for various difficulty settings. */
  private static final double[] ROAD_COST_BY_LEVEL = {0.7, 0.9, 1.2};

  /** Tax income multiplier, for various difficulty settings. */
  private static final double[] TAX_INCOME_BY_LEVEL = {1.4, 1.2, 0.8};

  /** Annual maintenance cost of each police station. */
  private static final int POLICE_STATION_MAINTENANCE = 100;

  /** Annual maintenance cost of each fire station. */
  private static final int FIRE_STATION_MAINTENANCE = 100;

  private BudgetCalculation() {}

  public static BudgetNumbers calculate(BudgetBasis basis) {
    BudgetNumbers b = new BudgetNumbers();
    b.setTaxRate(Math.max(0, basis.taxRate()));
    b.setRoadPercent(Math.max(0.0, basis.roadPercent()));
    b.setFirePercent(Math.max(0.0, basis.firePercent()));
    b.setPolicePercent(Math.max(0.0, basis.policePercent()));

    b.setTaxIncome(
        (int)
            Math.round(
                basis.population()
                    * basis.landValueAverage()
                    / 120.0
                    * b.getTaxRate()
                    * TAX_INCOME_BY_LEVEL[basis.gameLevel()]));
    assert b.getTaxIncome() >= 0;

    b.setRoadRequest(
        (int)
            Math.round(
                (basis.roadTiles() + basis.railTiles() * 2)
                    * ROAD_COST_BY_LEVEL[basis.gameLevel()]));
    b.setFireRequest(FIRE_STATION_MAINTENANCE * basis.fireStations());
    b.setPoliceRequest(POLICE_STATION_MAINTENANCE * basis.policeStations());

    b.setRoadFunded((int) Math.round(b.getRoadRequest() * b.getRoadPercent()));
    b.setFireFunded((int) Math.round(b.getFireRequest() * b.getFirePercent()));
    b.setPoliceFunded((int) Math.round(b.getPoliceRequest() * b.getPolicePercent()));

    int yumDuckets = basis.funds() + b.getTaxIncome();
    assert yumDuckets >= 0;

    if (yumDuckets >= b.getRoadFunded()) {
      yumDuckets -= b.getRoadFunded();
      if (yumDuckets >= b.getFireFunded()) {
        yumDuckets -= b.getFireFunded();
        if (yumDuckets < b.getPoliceFunded()) {
          assert b.getPoliceRequest() != 0;

          b.setPoliceFunded(yumDuckets);
          b.setPolicePercent((double) b.getPoliceFunded() / b.getPoliceRequest());
        }
      } else {
        assert b.getFireRequest() != 0;

        b.setFireFunded(yumDuckets);
        b.setFirePercent((double) b.getFireFunded() / b.getFireRequest());
        b.setPoliceFunded(0);
        b.setPolicePercent(0.0);
      }
    } else {
      assert b.getRoadRequest() != 0;

      b.setRoadFunded(yumDuckets);
      b.setRoadPercent((double) b.getRoadFunded() / b.getRoadRequest());
      b.setFireFunded(0);
      b.setFirePercent(0.0);
      b.setPoliceFunded(0);
      b.setPolicePercent(0.0);
    }

    return b;
  }
}
