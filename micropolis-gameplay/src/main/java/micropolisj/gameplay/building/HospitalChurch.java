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

/** Hospitals and churches, which make way for houses when the city has too many of them. */
final class HospitalChurch extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 16;
  private static final int SIZE = 3;
  private static final int REMOVAL_ODDS = 21;

  HospitalChurch(CityParts parts) {
    super(parts);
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
   * @param need -1 if there are too many buildings of this kind
   */
  private void removeSurplus(int need) {
    if (need == -1 && getRandom().nextInt(REMOVAL_ODDS) == 0) {
      zonePlop(RESCLR);
    }
  }
}
