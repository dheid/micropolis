package micropolisj.presentation.client.forecast;

import java.util.Random;
import java.util.function.BooleanSupplier;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.view.CityOverlays;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.tool.ToolResult;
import micropolisj.gameplay.view.UnpoweredZones;

/**
 * An exact copy of the city of a checkpoint, without listeners. It shares nothing that changes with
 * the played city or another copy, so each may run on a thread of its own.
 */
final class CityCopy {
  /** How far from the place of the tool "around" reaches, in tiles. */
  private static final int RADIUS = 8;

  private final City city = new City(new Random(0));

  CityCopy(CityCheckpoint checkpoint) {
    city.getStorage().getCheckpoints().restore(checkpoint);
  }

  /** Places what the player would place, as the game does. */
  ToolResult use(Placement placement) {
    return placement.strokeOn(city.getToolTarget()).apply();
  }

  /** Lets the city live for the given weeks of its clock, or until nobody wants to know. */
  void advance(int weeks, BooleanSupplier abandoned) {
    int end = city.getSimulation().time().getCityTime() + weeks;
    while (city.getSimulation().time().getCityTime() < end && !abandoned.getAsBoolean()) {
      city.getSimulation().step().animate();
    }
  }

  Reading read(CityLocation location) {
    CityRecord values = city.getStorage().capture();
    return new Reading(
        city.getPopulation().getAsInt(),
        city.getBudget().getTotalFunds(),
        UnpoweredZones.centers(city.getMapSource().tiles()).size(),
        around(location),
        new Levels(values.landValueAverage(), values.crimeAverage(), values.pollutionAverage()));
  }

  private Levels around(CityLocation location) {
    int left = Math.max(0, location.getX() - RADIUS);
    int top = Math.max(0, location.getY() - RADIUS);
    int right = Math.min(city.getCityMap().getWidth() - 1, location.getX() + RADIUS);
    int bottom = Math.min(city.getCityMap().getHeight() - 1, location.getY() + RADIUS);
    CityRect area = new CityRect(left, top, right - left + 1, bottom - top + 1);
    CityOverlays overlays = city.getMapSource().overlays();
    return new Levels(
        average(overlays.landValue(), area),
        average(overlays.crime(), area),
        average(overlays.pollution(), area));
  }

  private static int average(OverlayView values, CityRect area) {
    long sum = 0;
    for (int y = area.getY(); y < area.getY() + area.getHeight(); y++) {
      for (int x = area.getX(); x < area.getX() + area.getWidth(); x++) {
        sum += values.valueAt(x, y);
      }
    }
    return (int) (sum / ((long) area.getWidth() * area.getHeight()));
  }
}
