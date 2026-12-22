// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.RESCLR;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.CityRule;

/** Hospitals and churches, which make way for houses when the city has too many of them. */
final class HospitalChurch extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 16;
  private static final int SIZE = 3;
  private static final int REMOVAL_ODDS = 21;
  private static final int JUST_RIGHT = 0;
  private static final int ONE_TOO_MANY = -1;

  private final CitySettings settings;

  HospitalChurch(CityParts parts) {
    super(parts);
    settings = parts.getSettings();
  }

  @Override
  protected void apply() {
    checkZonePower();
    if (getTile() == HOSPITAL) {
      maintain(CensusCounter.HOSPITAL, HOSPITAL);
      removeSurplus(getCensus().getNeedHospital());
    } else if (getTile() == CHURCH) {
      maintain(CensusCounter.CHURCH, CHURCH);
      removeSurplus(getCensus().getNeedChurch());
    }
  }

  private void maintain(CensusCounter counter, char center) {
    count(counter);
    repairZoneEvery(REPAIR_INTERVAL, center, SIZE);
  }

  /**
   * @param need the need of the city, see {@link micropolisj.gameplay.CensusView}
   */
  private void removeSurplus(int need) {
    if (isSurplus(need) && getRandom().nextInt(REMOVAL_ODDS) == 0) {
      zonePlop(RESCLR);
    }
  }

  /** With {@link CityRule#STEADY_SERVICES} one building more than needed stays (#1413). */
  private boolean isSurplus(int need) {
    return need < (settings.has(CityRule.STEADY_SERVICES) ? ONE_TOO_MANY : JUST_RIGHT);
  }
}
