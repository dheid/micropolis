// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.budget;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.economy.LoanControl;
import micropolisj.presentation.client.text.GameFormats;

/** What the loan section of the budget form shows and does. */
@RequiredArgsConstructor
public final class LoanModel {
  /** The amount that one press of Borrow or Repay moves. */
  public static final int STEP = 1_000;

  private final LoanControl loan;
  private final IntSupplier funds;
  private final BooleanSupplier ruleIsOn;

  /** The section is shown while the rule is on and as long as a debt is left, which outlives it. */
  public boolean isShown() {
    return ruleIsOn.getAsBoolean() || loan.getDebt() > 0;
  }

  public String getDebtText() {
    return GameFormats.funds(loan.getDebt());
  }

  public String getAvailableCreditText() {
    return GameFormats.funds(loan.getAvailableCredit());
  }

  /** The interest accrued so far this year, which the next settlement charges. */
  public String getInterestDueText() {
    return GameFormats.funds(loan.getInterestDue());
  }

  public static int getInterestPercent() {
    return CityLoan.INTEREST_PERCENT;
  }

  public static String getStepText() {
    return GameFormats.funds(STEP);
  }

  public boolean canBorrow() {
    return loan.getAvailableCredit() > 0;
  }

  public boolean canRepay() {
    return loan.getDebt() > 0 && funds.getAsInt() > 0;
  }

  /** Borrows one step, or what is left of the credit; the funds change at once. */
  public void borrow() {
    loan.borrow(STEP);
  }

  /** Repays one step, or what the debt and the funds allow; the funds change at once. */
  public void repay() {
    loan.repay(STEP);
  }
}
