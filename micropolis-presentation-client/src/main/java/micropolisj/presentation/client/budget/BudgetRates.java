// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.budget;

import micropolisj.gameplay.economy.BudgetControl;

/** The tax rate and funding levels the player can change in the budget form. */
record BudgetRates(int tax, double road, double fire, double police) {

  static BudgetRates from(BudgetControl budget) {
    return new BudgetRates(
        budget.getCityTax(),
        budget.getRoadPercent(),
        budget.getFirePercent(),
        budget.getPolicePercent());
  }

  void restore(BudgetControl budget) {
    budget.chooseCityTax(tax);
    budget.fundRoads(road);
    budget.fundFireStations(fire);
    budget.fundPoliceStations(police);
  }
}
