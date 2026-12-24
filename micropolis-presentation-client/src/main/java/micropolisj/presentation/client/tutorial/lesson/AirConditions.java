// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial.lesson;

import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;
import micropolisj.presentation.client.tutorial.StepCondition;

/** When the town gets its power without smoke where people live. */
final class AirConditions {
  // the distance in tiles from which the smoke of a coal plant no longer reaches the homes
  private static final int FAR_FROM_HOMES = 20;
  // the pollution at the homes, of 255 at most, below which the lesson calls the air clean
  private static final int CLEAN_AIR = 22;

  private AirConditions() {}

  /** A solar or nuclear plant stands in the city, or a coal plant far from all homes. */
  static StepCondition powerWithoutSmokeAtHomes() {
    return city ->
        !Buildings.centers(city.tiles(), TileConstants.SOLAR_PLANT).isEmpty()
            || !Buildings.centers(city.tiles(), TileConstants.NUCLEAR).isEmpty()
            || Buildings.centers(city.tiles(), TileConstants.POWERPLANT).stream()
                .anyMatch(plant -> isFarFromHomes(city.tiles(), plant));
  }

  /**
   * The air at the homes is clean, all of them still have power and no coal plant is left beside
   * them: the wind alone clears the air for some months.
   */
  static StepCondition cleanAirAtPoweredHomes() {
    return city ->
        Buildings.centers(city.tiles(), TileConstants.POWERPLANT).stream()
                .allMatch(plant -> isFarFromHomes(city.tiles(), plant))
            && Homes.averageAtMost(city.tiles(), city.overlays().pollution(), CLEAN_AIR)
            && !homesWithoutPower().holds(city);
  }

  static StepCondition homesWithoutPower() {
    return city ->
        Homes.places(city.tiles()).stream()
            .anyMatch(home -> !city.tiles().isTilePowered(home.getX(), home.getY()));
  }

  private static boolean isFarFromHomes(TileView tiles, CityLocation plant) {
    return Homes.all(
        tiles,
        home ->
            Math.max(Math.abs(home.getX() - plant.getX()), Math.abs(home.getY() - plant.getY()))
                >= FAR_FROM_HOMES);
  }
}
