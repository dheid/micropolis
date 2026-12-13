// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.engine.economy;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** Money of the city and the funding levels of its departments. */
public class CityBudget {
  private static final int DEFAULT_TAX = 7;
  private static final int MAX_TAX = 20;

  /** Leaves enough room below {@link Integer#MAX_VALUE} for the income still to come. */
  private static final int MAX_LOADED_FUNDS = 1_000_000_000;

  /** The tax rate the player chose, in percent. */
  @Getter @Setter private int cityTax = DEFAULT_TAX;

  /** The share of the requested road funding the player grants, between 0 and 1. */
  @Getter @Setter private double roadPercent = 1.0;

  /** The share of the requested police funding the player grants, between 0 and 1. */
  @Getter @Setter private double policePercent = 1.0;

  /** The share of the requested fire department funding the player grants, between 0 and 1. */
  @Getter @Setter private double firePercent = 1.0;

  /** The tax rate the demand reacts to, taken over at the last collection. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int taxEffect = DEFAULT_TAX;

  /** Condition of the roads and rails, up to 32. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int roadEffect = 32;

  /** Strength of the police, up to 1000. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int policeEffect = 1000;

  /** Strength of the fire department, up to 1000. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int fireEffect = 1000;

  /** Net change of the funds in the last year. */
  @Getter
  @Setter(AccessLevel.PACKAGE)
  private int cashFlow;

  /** The amount of cash on hand. */
  @Getter @Setter private int totalFunds;

  /** Amount of taxes collected so far in the current financial period (in 1/TAXFREQ's). */
  @Getter @Setter private int taxFund;

  /** Amount of prepaid road maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int roadFundEscrow;

  /** Amount of prepaid fire station maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int fireFundEscrow;

  /** Amount of prepaid police station maintenance (in 1/TAXFREQ's). */
  @Getter @Setter private int policeFundEscrow;

  /** City files are untrusted, so replace values the simulation can never produce. */
  public void sanitizeLoaded() {
    if (cityTax < 0 || cityTax > MAX_TAX) {
      cityTax = DEFAULT_TAX;
    }
    taxEffect = cityTax;
    totalFunds = Math.clamp(totalFunds, 0, MAX_LOADED_FUNDS);
    roadPercent = Math.clamp(roadPercent, 0.0, 1.0);
    firePercent = Math.clamp(firePercent, 0.0, 1.0);
    policePercent = Math.clamp(policePercent, 0.0, 1.0);
  }
}
