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
import micropolisj.gameplay.setting.CityRule;

/**
 * Everything a budget form shows and changes: the rates with the balance, the options and the loan.
 */
public record BudgetForm(BudgetModel model, BudgetOptionsModel options, LoanModel loan) {

  /** The form of the budget of a city; showing it changes nothing in the city. */
  public static BudgetForm from(
      BudgetControl budget, Supplier<BudgetNumbers> forecast, CitySettings settings) {
    return new BudgetForm(
        new BudgetModel(budget, forecast, settings::getOptions),
        new BudgetOptionsModel(settings),
        new LoanModel(
            budget.getLoan(), budget::getTotalFunds, () -> settings.has(CityRule.MUNICIPAL_LOAN)));
  }
}
