// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.budget;

import java.util.function.Supplier;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.economy.BudgetControl;
import micropolisj.gameplay.economy.BudgetNumbers;

/** Everything a budget form shows and changes: the rates, the options and the balance table. */
public record BudgetForm(BudgetModel model, BudgetOptionsModel options, BalanceTable balance) {

  /** The form of the budget of a city; showing it changes nothing in the city. */
  public static BudgetForm from(
      BudgetControl budget, Supplier<BudgetNumbers> forecast, CitySettings settings) {
    return new BudgetForm(
        new BudgetModel(budget, forecast),
        new BudgetOptionsModel(settings),
        BalanceTable.from(budget));
  }
}
