// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.client.budget;

import micropolisj.presentation.client.text.GameFormats;

/**
 * A formatted amount of the balance table and its {@link AmountTone}; income and expenses carry a
 * sign, so that the tone is not told by color alone.
 */
public record BalanceAmount(String text, AmountTone tone) {

  /** The cash of the city at a moment, without a sign. */
  public static BalanceAmount cash(int funds) {
    return new BalanceAmount(GameFormats.funds(funds), AmountTone.NEUTRAL);
  }

  /** Money that came in. */
  public static BalanceAmount income(int amount) {
    return change(amount);
  }

  /** Money that went out. */
  public static BalanceAmount expense(int amount) {
    return change(-amount);
  }

  private static BalanceAmount change(int change) {
    AmountTone tone = AmountTone.NEUTRAL;
    if (change > 0) {
      tone = AmountTone.GAIN;
    } else if (change < 0) {
      tone = AmountTone.LOSS;
    }
    return new BalanceAmount(GameFormats.fundsChange(change), tone);
  }
}
