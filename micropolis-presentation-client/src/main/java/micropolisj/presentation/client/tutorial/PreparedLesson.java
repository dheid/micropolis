// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.tutorial;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;

/**
 * A lesson the player can start, with the city it is played in.
 *
 * @param lesson the steps
 * @param found turns an empty city into the city of the lesson
 * @param startPlace what the map should show when the lesson starts
 */
public record PreparedLesson(
    Lesson lesson, Consumer<City> found, Supplier<CityLocation> startPlace) {
  /** The lessons there are, in the order they are offered. */
  public static final List<PreparedLesson> ALL =
      List.of(
          new PreparedLesson(
              GettingStartedLesson.LESSON,
              GettingStartedCity::found,
              GettingStartedCity::startPlace));

  /** The map the lesson is played on, to show it before the lesson is chosen. */
  public MapSource mapIn(Supplier<City> empty) {
    City city = empty.get();
    found.accept(city);
    return city.getMapSource();
  }
}
