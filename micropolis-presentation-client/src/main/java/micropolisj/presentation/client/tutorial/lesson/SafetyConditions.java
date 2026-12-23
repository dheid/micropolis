// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import micropolisj.foundation.map.TileConstants;
import micropolisj.presentation.client.tutorial.StepCondition;

/** When the homes are safe from crime and covered against fire. */
final class SafetyConditions {
  // the crime at the homes, of 250 at most, below which the lesson calls it stopped
  private static final int LITTLE_CRIME = 60;
  // the police cover at the homes of a town that did something for it; the city starts at 135
  private static final int MORE_POLICE = 170;
  // the fire cover above which a station is close and funded enough to matter
  private static final int COVERED = 100;

  private SafetyConditions() {}

  /**
   * The crime at the homes rises and falls with who lives there, at times below the mark on its
   * own, so the police have to be stronger than at the start as well.
   */
  static StepCondition policeStoppedTheCrime() {
    return city ->
        Homes.averageAtMost(city.tiles(), city.overlays().crime(), LITTLE_CRIME)
            && Homes.averageAtLeast(city.tiles(), city.overlays().policeCoverage(), MORE_POLICE);
  }

  static StepCondition everyHomeCoveredAgainstFire() {
    return city ->
        Homes.all(
            city.tiles(),
            home -> city.overlays().fireCoverage().valueAt(home.getX(), home.getY()) > COVERED);
  }

  static StepCondition policeStationWithoutPower() {
    return city -> Buildings.anyWithoutPower(city.tiles(), TileConstants.POLICESTATION);
  }

  static StepCondition fireStationWithoutPower() {
    return city -> Buildings.anyWithoutPower(city.tiles(), TileConstants.FIRESTATION);
  }
}
